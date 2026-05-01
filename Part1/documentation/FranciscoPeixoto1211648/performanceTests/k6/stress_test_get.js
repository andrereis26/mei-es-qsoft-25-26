import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';
import { htmlReport } from 'https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js';

// Custom metrics
const responseTimeTrend = new Trend('GET_response_time');
const errorRate = new Rate('GET_error_rate');

// Config for Stress Test
export const options = {
  stages: [
        // ramp-up in 10 small steps (30s total)
        { duration: '3s', target: 10 },
        { duration: '3s', target: 20 },
        { duration: '3s', target: 30 },
        { duration: '3s', target: 40 },
        { duration: '3s', target: 50 },
        { duration: '3s', target: 60 },
        { duration: '3s', target: 70 },
        { duration: '3s', target: 80 },
        { duration: '3s', target: 90 },
        { duration: '3s', target: 100 },

        { duration: '2m', target: 100 }, // hold 200 VUs steady for 2 minutes

        { duration: '30s', target: 0 }, // ramp-down gracefully
    ],

    thresholds: {
        'GET_response_time': [
            'p(95)<2000', // maximum allowed latency ≤ 2000 ms
        ],
        'GET_error_rate': [
            'rate<0.05', // error rate under stress < 5%
        ]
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

  // Assertions (relaxed for stress scenario)
  check(res, {
    'status is 200 or 4xx under load': (r) => r.status === 200 || (r.status >= 400 && r.status < 500),
    'response time < 2000ms': (r) => r.timings.duration <= 2000,
  });

  sleep(0.2);
}

// Generate HTML & JSON reports at the end
export function handleSummary(data) {
  return {
    '../../performanceTests/k6/reports/stress_test_get_report.html': htmlReport(data),
    '../../performanceTests/k6/reports/stress_test_get_results.json': JSON.stringify(data, null, 2),
  };
}
