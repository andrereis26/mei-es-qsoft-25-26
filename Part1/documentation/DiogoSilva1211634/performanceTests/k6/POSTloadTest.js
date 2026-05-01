import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';
import { SharedArray } from 'k6/data';
import { htmlReport } from "https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js";
import papaparse from 'https://cdn.jsdelivr.net/npm/papaparse@5.4.1/papaparse.min.js';
import exec from 'k6/execution'; 

const responseTimeTrend = new Trend('POST_users_response_time');
const errorRate = new Rate('POST_users_error_rate');

const dataset = new SharedArray('users', function () {
  const f = open('../csvData/Post.csv');
  const parsed = papaparse.parse(f, { header: false }).data;
  return parsed.filter(row => row.length >= 3 && row[0].trim() !== ''); 
});

export const options = {
  scenarios: {
    load_test: {
      executor: 'per-vu-iterations',
      vus: 10,         
      iterations: 2,   
    },
  },
  thresholds: {
    POST_users_response_time: [
      'p(99)<1000' 
    ],
    POST_users_error_rate: [
      'rate<0.05'
    ]
  }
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
  if (!token) throw new Error('❌ Login failed — token não obtido!');
  return { token };
}

export default function (data) {
  const authToken = data.token;

  const iterationIndex = exec.scenario.iterationInTest;
  const row = dataset[iterationIndex % dataset.length]; 

  const [username, password, role] = row;

  const payload = JSON.stringify({
    username: username.trim(),
    password: password.trim(),
    role: role.trim(),
  });

  const res = http.post(`${BASE_URL}/api/users`, payload, {
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${authToken}`,
    },
  });

  responseTimeTrend.add(res.timings.duration);
  errorRate.add(res.status >= 400);

  check(res, {
    'status é 201': (r) => r.status === 201,
    'tempo de resposta < 500ms': (r) => r.timings.duration < 500,
  });

  sleep(1);
}

export function handleSummary(data) {
  return {
    "../../toolsReports/k6/loadTest/POST_users_report.html": htmlReport(data),
    "../../toolsReports/k6/loadTest/POST_users_results.json": JSON.stringify(data, null, 2),
  };
}
