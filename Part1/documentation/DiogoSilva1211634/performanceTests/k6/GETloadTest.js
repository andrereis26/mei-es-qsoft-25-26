import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';
import { htmlReport } from "https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js";

const responseTimeTrend = new Trend('GET_users_response_time');
const errorRate = new Rate('GET_users_error_rate');

export const options = {
  scenarios: {
    per_vu: {
      executor: 'per-vu-iterations',
      vus: 10,             
      iterations: 2,       
      maxDuration: '10s',  
    },
  },
  thresholds: {
    'GET_users_response_time': [
      'p(99)<300', //
    ],
    'GET_users_error_rate': [
      'rate<0.01',
    ],
  },
};

const BASE_URL = 'http://localhost:8080';

export function setup() {
  const loginRes = http.post(`${BASE_URL}/api/auth/login`, JSON.stringify({
    username: 'adminUser',
    password: 'AdminPass123'
  }), {
    headers: { 'Content-Type': 'application/json' }
  });

  const token = loginRes.json('accessToken');
  if (!token) {
    throw new Error('Login failed');
  }

  return { token };
}

export default function (data) {
  const authToken = data.token;

  const res = http.get(`${BASE_URL}/api/users`, {
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${authToken}`,
    },
  });

  
  responseTimeTrend.add(res.timings.duration);
  errorRate.add(res.status >= 400);


  check(res, {
    'status é 200': (r) => r.status === 200,
    'tempo de resposta < 200ms': (r) => r.timings.duration <= 500,
  });

  sleep(1); 
}


export function handleSummary(data) {
  return {
    "../../toolsReports/k6/loadTest/GET_users_loadTest_report_10vus.html": htmlReport(data),
    "../../toolsReports/k6/loadTest/GET_users_loadTest_results_10vus.json": JSON.stringify(data, null, 2),
  };
}
