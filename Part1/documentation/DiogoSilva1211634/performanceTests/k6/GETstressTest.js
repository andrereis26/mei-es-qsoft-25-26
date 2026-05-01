import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';
import { htmlReport } from "https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js";

const responseTimeTrend = new Trend('GET_users_response_time');
const errorRate = new Rate('GET_users_error_rate');

export const options = {
    stages: [
        { duration: '30s', target: 100 }, 
        { duration: '2m', target: 100 }, 
        { duration: '30s', target: 0 },  
    ],
    thresholds: {
        GET_users_error_rate: ['rate<0.05'],      
        GET_users_response_time: [
            'p(95)<2000',
            'p(99)<3000' // p99 deve ser inferior a 3000ms (ajusta conforme necessário)
        ],  
    },
};

const BASE_URL = 'http://localhost:8080';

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

export default function (data) {
    const authToken = data.token;

    const res = http.get(`${BASE_URL}/api/users`, {
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${authToken}`,
        },
    });

    responseTimeTrend.add(res.timings.duration);
    errorRate.add(res.status >= 400);

    check(res, {
        'status é 200': (r) => r.status === 200,
        'tempo de resposta < 2000ms': (r) => r.timings.duration <= 2000,
    });

    sleep(1); 
}

export function handleSummary(data) {
    return {
        "../../toolsReports/k6/stressTest/GET_users_stressTest_report_100vus.html": htmlReport(data),
        "../../toolsReports/k6/stressTest/GET_users_stressTest_results_100vus.json": JSON.stringify(data, null, 2),
    };
}
