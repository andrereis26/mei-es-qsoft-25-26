import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';
import { htmlReport } from "https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js";

// custom metrics
const responseTimeTrend = new Trend('GET_response_time');
const errorRate = new Rate('GET_error_rate');

// config
export const options = {
  scenarios: {
    per_vu: {
      executor: 'per-vu-iterations',
      vus: 40,
      iterations: 2, // each VU runs 2 iterations
      maxDuration: '10s', // ramp-up and total duration
    },
  },
};
// login step to obtain auth token
const BASE_URL = 'http://localhost:8080';

let authToken;

// Setup function runs *once* before the test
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

// test execution
export default function (data) {
    authToken = data.token;

    const res = http.get(`${BASE_URL}/api/work-logs/task/DesignPhase?projectName=AlphaProject`, {
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${authToken}`,
        },
    });

    // metrics
    responseTimeTrend.add(res.timings.duration);
    errorRate.add(res.status >= 400);

    // checks (assertions)
    check(res, {
        'status is 200': (r) => r.status === 200,
        'response time < 500ms': (r) => r.timings.duration <= 500,
    });

    sleep(1); // simulate a short sleep time between requests
}

// generate HTML & JSON report automatically at the end
export function handleSummary(data) {
    return {
        "../../toolsReports/k6/loadTest/GET_loadTest_report.html": htmlReport(data),
        "../../toolsReports/k6/loadTest/GET_loadTest_results.json": JSON.stringify(data, null, 2)
    };
}