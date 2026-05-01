import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';
import { SharedArray } from 'k6/data';
import papaparse from 'https://jslib.k6.io/papaparse/5.1.1/index.js';
import { htmlReport } from 'https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js';

// Custom metrics
const responseTimeTrend = new Trend('POST_response_time');
const errorRate = new Rate('POST_error_rate');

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
        'POST_response_time': [
            'p(95)<2000', // maximum allowed latency ≤ 2000 ms
        ],
        'POST_error_rate': [
            'rate<0.05', // error rate under stress < 5%
        ]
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

  const task = tasks[__VU % tasks.length];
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

  // Assertions (relaxed for stress scenario)
  check(res, {
    'status is 201 or 4xx under load': (r) => r.status === 201 || (r.status >= 400 && r.status < 500),
    'response time < 2000ms': (r) => r.timings.duration <= 2000,
  });

  sleep(0.2);
}

// Generate HTML & JSON reports at the end
export function handleSummary(data) {
  return {
    '../../performanceTests/k6/reports/stress_test_post_report.html': htmlReport(data),
    '../../performanceTests/k6/reports/stress_test_post_results.json': JSON.stringify(data, null, 2),
  };
}
