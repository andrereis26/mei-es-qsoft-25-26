import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';
import { htmlReport } from 'https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js';

// Custom metrics
const responseTimeTrend = new Trend('GET_response_time');
const errorRate = new Rate('GET_error_rate');

// Config
export const options = {
  scenarios: {
    get_tasks: {
      executor: 'constant-vus',
      vus: 30, // Load test: <30 concurrent users
      duration: '1m', // total test duration with no ramp-down
      startTime: '0s',
    },
  },
};

const BASE_URL = 'http://localhost:8080';
let authToken;

// Example task IDs for GET /api/tasks/{id}
const taskIds = [
  "b8f2a424-b080-4833-93f9-a2eefdce6d55",
  "cf46109a-c3c2-45ba-95d3-fd6942ee93ef",
  "6a38b7f2-4e15-429e-834f-59f17e0a244c",
  "b920333c-0027-47ae-a6e9-c0359c8732d4",
  "e6ad5e0a-c97d-4cdb-bc51-5ab4a8b0fc7e"
];

// Setup function to obtain auth token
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

  // Pick a random task ID to fetch
  const taskId = taskIds[Math.floor(Math.random() * taskIds.length)];

  const res = http.get(`${BASE_URL}/api/tasks/${taskId}`, {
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
    'status is 200': (r) => r.status === 200,
    'response time < 1000ms': (r) => r.timings.duration <= 1000,
  });

  sleep(0.5);
}

// Generate HTML & JSON reports at the end
export function handleSummary(data) {
  return {
    '../../performanceTests/k6/reports/load_test_get_report.html': htmlReport(data),
    '../../performanceTests/k6/reports/load_test_get_results.json': JSON.stringify(data, null, 2),
  };
}
