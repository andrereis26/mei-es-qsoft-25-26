import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';
import { htmlReport } from "https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js";

// custom metrics
const responseTime = new Trend('GET_response_time', true);
const errorRate = new Rate('GET_error_rate');
const BASE_URL = 'http://localhost:8080';

// config
export const options = {
    stages: [
        { duration: '20s', target: 100 },  // ramp-up: 100 VUs over 20 seconds
        { duration: '4m40s', target: 100 }, // steady load for 4 minutes and 40 seconds
    ],
    thresholds: {
        'GET_response_time': ['p(95)<1000'], // 95% requests should be under 1000ms
        'GET_error_rate': ['rate<0.01'], // error rate should be < 1%
    },
};

// setup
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

// execution
export default function (data) {
    const res = http.get(`${BASE_URL}/api/projects`, {
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${data.token}`,
        },
    });

    // Add metrics
    responseTime.add(res.timings.duration);
    errorRate.add(res.status >= 400);

    // checks
    check(res, {
        'status is 200': (r) => r.status === 200,
        'response < 1000ms': (r) => r.timings.duration < 1000,
    });

    sleep(1); // 1 second delay between requests per thread
}

// generate HTML & JSON report automatically
export function handleSummary(data) {
    return {
        "../../toolsReports/k6/soakTest/GET_soakTest_report.html": htmlReport(data),
        "../../toolsReports/k6/soakTest/GET_soakTest_results.json": JSON.stringify(data, null, 2)
    };
}