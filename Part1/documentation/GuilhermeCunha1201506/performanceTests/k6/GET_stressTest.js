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


export default function (data) {
    const authToken = data.token;

    const body = JSON.stringify({
        projectName: `Project_${Math.random().toString(36).substr(2, 9)}`,
        startDate: '2025-01-01',
        endDate: '2025-12-31',
        description: 'Projeto de teste para desempenho',
        status: 'active'
    });

    const res = http.post(`${BASE_URL}/api/projects`, body, {
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${authToken}`,
        },
    });

    responseTimeTrend.add(res.timings.duration);
    errorRate.add(res.status >= 400);

    check(res, {
        'status é 201': (r) => r.status === 201,
        'tempo de resposta < 500ms': (r) => r.timings.duration <= 500,
    });

    sleep(1);
}

export function handleSummary(data) {
    return {
        "../../toolsReports/k6/stressTest/GET_stressTest_report.html": htmlReport(data),
        "../../toolsReports/k6/stressTest/GET_stressTest_results.json": JSON.stringify(data, null, 2),
    };
}
