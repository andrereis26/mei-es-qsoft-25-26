import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';
import { htmlReport } from "https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js";

// custom metrics
const responseTimeTrend = new Trend('POST_response_time');
const errorRate = new Rate('POST_error_rate');

// config
export const options = {
    stages: [
        { duration: '30s', target: 100 }, // ramp-up period: 100 users over 30s
        { duration: '3m', target: 100 },  // steady load for 3 minutes
        { duration: '30s', target: 0 },   // ramp-down period: 0 users over 30s
    ],
    thresholds: {
        'POST_response_time': [
            'p(95)<500', // 95% of requests should be under 500ms
            'p(99)<700', // 99% of requests should be under 700ms
            'avg<300',   // average response time should be under 300ms
        ],
        'POST_error_rate': [
            'rate<0.05', // error rate should be less than 5%
        ],
    },
};

// base URL
const BASE_URL = 'http://localhost:8080';

// auth token setup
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
    const authToken = data.token;

    const body = JSON.stringify({
        name: `Project${Math.random().toString(36).substr(2, 9)}`,
        deadline: '2026-01-15',
        budget: 95000.00,
        hourlyRate: 85.00,
        totalEstimatedHours: 600.0,
        managerUsername: 'manager1',
    });

    const res = http.post(`${BASE_URL}/api/projects`, body, {
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${authToken}`,
        },
    });

    // Add metrics
    responseTimeTrend.add(res.timings.duration);
    errorRate.add(res.status >= 400);

    // checks
    check(res, {
        'status é 201': (r) => r.status === 201, // Expecting 201 Created for successful project creation
        'tempo de resposta < 500ms': (r) => r.timings.duration <= 500, // Response time should be under 500ms
    });

    sleep(1); // 1 second delay between requests per thread
}

// generate HTML & JSON report automatically
export function handleSummary(data) {
    return {
        "../../toolsReports/k6/stressTest/POST_stressTest_report.html": htmlReport(data),
        "../../toolsReports/k6/stressTest/POST_stressTest_results.json": JSON.stringify(data, null, 2)
    };
}
