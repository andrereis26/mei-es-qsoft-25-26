import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';
import { htmlReport } from "https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js";

const responseTimeTrend = new Trend('POST_users_response_time');
const errorRate = new Rate('POST_users_error_rate');

const BASE_URL = 'http://localhost:8080';

export const options = {
    stages: [
        { duration: '20s', target: 10 },  
        { duration: '4m40s', target: 10 }, 
    ],
    thresholds: {
        POST_users_error_rate: ['rate<0.01'],     
        POST_users_response_time: [
            'avg<1000',
            'p(99)<1500' // p99 deve ser inferior a 1500ms (ajusta conforme necessário)
        ],   
    },
};

export function setup() {
    const loginRes = http.post(`${BASE_URL}/api/auth/login`, JSON.stringify({
        username: 'adminUser',
        password: 'AdminPass123',
    }), {
        headers: { 'Content-Type': 'application/json' }
    });

    const token = loginRes.json('accessToken');

    if (!token) {
        throw new Error('❌ Login failed — token não obtido!');
    }

    return { token };
}

export default function (data) {
    const authToken = data.token;

    const randomInt = Math.floor(Math.random() * 100000);

    const payload = JSON.stringify({
        username: `Alexandre${Math.random().toString(36).substr(2, 9)}`,
        password: '12345679',
        role: 'EMPLOYEE',
    });

    const headers = {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${authToken}`, 
    };

    const res = http.post(`${BASE_URL}/api/users`, payload, { headers });

    responseTimeTrend.add(res.timings.duration);
    errorRate.add(res.status >= 400);

    check(res, {
        'status é 201': (r) => r.status === 201,
        'tempo de resposta < 1000ms': (r) => r.timings.duration <= 1000,
    });

    sleep(1); 
}

export function handleSummary(data) {
    return {
        "../../toolsReports/k6/soakTest/POST_users_soakTest_report_10vus.html": htmlReport(data),
        "../../toolsReports/k6/soakTest/POST_users_soakTest_results_10vus.json": JSON.stringify(data, null, 2),
    };
}
