import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate, Counter } from 'k6/metrics';
import { htmlReport } from "https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js";

const responseTimeTrend = new Trend('GET_response_time');
const errorRate = new Rate('GET_error_rate');

export const options = {
    stages: [
        { duration: '10s', target: 10000 },
        { duration: '20s', target: 10000 }, 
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
    authToken = data.token;

    const res = http.get(`${BASE_URL}/api/work-logs/task/DesignPhase?projectName=AlphaProject`, {
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${authToken}`,
        },
    });

    const latency = res.timings.duration;
    responseTimeTrend.add(latency);
    errorRate.add(res.status >= 400);

    // Assertions
    check(res, {
        'status is 200': (r) => r.status === 200,
        'response time < 2000ms': (r) => r.timings.duration <= 2000,
    });
    sleep(1); // simulate realistic pacing
}


export function handleSummary(data) {
    return {
        "../../toolsReports/k6/stressTest/GET_stressTest_academic_report.html": htmlReport(data),
        "../../toolsReports/k6/stressTest/GET_stressTest_academic_results.json": JSON.stringify(data, null, 2),
    };
}
