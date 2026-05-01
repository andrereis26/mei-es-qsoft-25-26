import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';
import { htmlReport } from "https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js";

const responseTimeTrend = new Trend('GET_response_time');
const errorRate = new Rate('GET_error_rate');

export const options = {
    vus: 40,
    iterations: 80,
    thresholds: {
        'http_reqs': ['count > 80'],
        'GET_response_time': ['p(95)<500'],
        'GET_error_rate': ['rate<0.05'],
    },
};

const BASE_URL = 'http://localhost:8080';

let authToken;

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
    authToken = data.token;

    const res = http.get(`${BASE_URL}/api/work-logs/task/DesignPhase?projectName=AlphaProject`, {
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${authToken}`,
        },
    });

    responseTimeTrend.add(res.timings.duration);
    errorRate.add(res.status >= 400);

    check(res, {
        'status is 200': (r) => r.status === 200,
        'response time < 500ms': (r) => r.timings.duration <= 500,
    });

    sleep(1);
}

export function handleSummary(data) {
    return {
        "../../toolsReports/k6/loadTest/GET_loadTest_report.html": htmlReport(data),
        "../../toolsReports/k6/loadTest/GET_loadTest_results.json": JSON.stringify(data, null, 2)
    };
}
