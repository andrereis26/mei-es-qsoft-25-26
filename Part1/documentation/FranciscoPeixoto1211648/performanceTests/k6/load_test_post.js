import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';
import { SharedArray } from 'k6/data';
import papaparse from 'https://jslib.k6.io/papaparse/5.1.1/index.js';
import { htmlReport } from 'https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js';

// Custom metrics
const responseTimeTrend = new Trend('POST_response_time');
const errorRate = new Rate('POST_error_rate');

// Config
export const options = {
  scenarios: {
    post_tasks: {
      executor: 'per-vu-iterations',
      vus: 25, // Load test: <30 concurrent users
      iterations: 2, // each VU will run 2 iterations
      maxDuration: '1m',
    },
  },
};

// Load CSV
const tasks = new SharedArray('tasks', function () {
  return papaparse.parse(open('../csv/tasks_data.csv'), { header: false }).data;
});

const BASE_URL = 'http://localhost:8080';
let authToken;

// Login step to obtain auth token
export function setup() {
  const loginRes = http.post(`${BASE_URL}/api/auth/login`, JSON.stringify({
    username: 'adminUser',
    password: 'AdminPass123',
  }), {
    headers: { 'Content-Type': 'application/json' },
  });

  const token = loginRes.json('accessToken');
  if (!token) {
    throw new Error('Login failed');
  }

  return { token };
}

// Test execution
export default function (data) {
  authToken = data.token;
  
  const task = tasks[__ITER % tasks.length];
  const payload = JSON.stringify({
    title: task[0],
    estimatedHours: parseInt(task[1]),
    status: task[2],
    totalLoggedHours: parseInt(task[3]),
    projectName: task[4],
    assignedEmployeeUsername: task[5],
  });

  const res = http.post(`${BASE_URL}/api/tasks`, payload, {
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${authToken}`,
    },
  });

  // Custom metrics
  responseTimeTrend.add(res.timings.duration);
  errorRate.add(res.status >= 400);

  // Assertions
  check(res, {
    'status is 201': (r) => r.status === 201,
    'response time < 1000ms': (r) => r.timings.duration <= 1000,
  });

  sleep(1);
}

// Generate HTML & JSON reports at the end
export function handleSummary(data) {
  return {
    '../../performanceTests/k6/reports/load_test_post_report.html': htmlReport(data),
    '../../performanceTests/k6/reports/load_test_post_results.json': JSON.stringify(data, null, 2),
  };
}
