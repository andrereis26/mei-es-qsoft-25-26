import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate, Counter } from 'k6/metrics';
import { SharedArray } from 'k6/data';
import { htmlReport } from "https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js";
import papaparse from 'https://cdn.jsdelivr.net/npm/papaparse@5.4.1/papaparse.min.js';

const responseTimeTrend = new Trend('PUT_response_time');
const errorRate = new Rate('PUT_error_rate');


// load CSV dataset once
const dataset = new SharedArray('projects', function () {
    const f = open('../csvData/POST_data.csv');
    return papaparse.parse(f, { header: false }).data; // rows
});

export const options = {
    stages: [
        { duration: '30s', target: 200 },
        { duration: '3m', target: 200 },
    ],

    thresholds: {
        'PUT_response_time': [
            'p(95)<2000', // maximum allowed latency ≤ 2000 ms
        ],
        'PUT_error_rate': [
            'rate<0.05', // error rate under stress < 5%
        ]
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

    // select a random row from CSV dataset
    const rowIndex = Math.floor(Math.random() * dataset.length);
    const row = dataset[rowIndex];

    // map CSV columns to body
    const body = JSON.stringify({
        projectName: row[1],
        comment: row[2]
    });

    const res = http.put(`${BASE_URL}/api/reports/${row[0]}`, body, {
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${authToken}`,
        },
    });

    const latency = res.timings.duration;
    responseTimeTrend.add(latency);
    errorRate.add(res.status >= 400);

    // checks
    check(res, {
        'status is 200': (r) => r.status === 200,
        'response time < 2000ms': (r) => r.timings.duration <= 2000,
    });

    sleep(1); // simulate user think time
}

// generate HTML & JSON report automatically
export function handleSummary(data) {
    return {
        "../../toolsReports/k6/stressTest/PUT_stressTest_report.html": htmlReport(data),
        "../../toolsReports/k6/stressTest/PUT_stressTest_results.json": JSON.stringify(data, null, 2)
    };
}
