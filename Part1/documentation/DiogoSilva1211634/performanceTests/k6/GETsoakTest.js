import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';
import { htmlReport } from "https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js";

const responseTime = new Trend('GET_users_response_time', true);
const errorRate = new Rate('GET_users_error_rate');

const BASE_URL = 'http://localhost:8080';

export const options = {
    stages: [
        { duration: '20s', target: 10 },   
        { duration: '4m40s', target: 10 }, 
    ],
    thresholds: {
        GET_users_error_rate: ['rate<0.01'],     
        GET_users_response_time: [
            'avg<1000',
            'p(99)<1500' 
        ],   
    },
};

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
    const res = http.get(`${BASE_URL}/api/users`, {
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${data.token}`,
        },
    });

    responseTime.add(res.timings.duration);
    errorRate.add(res.status >= 400);

    check(res, {
        'status é 200': (r) => r.status === 200,
        'tempo de resposta < 1000ms': (r) => r.timings.duration < 1000,
    });

    sleep(1); 
}

export function handleSummary(data) {
    return {
        "../../toolsReports/k6/soakTest/GET_users_soakTest_report_10vus.html": htmlReport(data),
        "../../toolsReports/k6/soakTest/GET_users_soakTest_results_10vus.json": JSON.stringify(data, null, 2),
    };
}
