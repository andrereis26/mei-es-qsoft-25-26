import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';
import { SharedArray } from 'k6/data';
import { htmlReport } from "https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js";
import papaparse from 'https://cdn.jsdelivr.net/npm/papaparse@5.4.1/papaparse.min.js';

// custom metrics
const responseTimeTrend = new Trend('POST_response_time');
const errorRate = new Rate('POST_error_rate');

// load CSV dataset once
const dataset = new SharedArray('worklogs', function () {
    const f = open('../csvData/POST_data.csv');
    return papaparse.parse(f, { header: false }).data; // rows
});

// config
export const options = {
    scenarios: {
        per_vu: {
            executor: 'per-vu-iterations',
            vus: 40,
            iterations: 2, // each VU runs 2 iterations
            maxDuration: '30s', // adjust duration as needed
        },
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
        taskTitle: row[0],
        projectName: row[1],
        employeeUsername: row[2],
        date: row[3],
        hoursWorked: Number(row[4])
    });

    const res = http.post(`${BASE_URL}/api/work-logs`, body, {
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${authToken}`,
        },
    });

    // metrics
    responseTimeTrend.add(res.timings.duration);
    errorRate.add(res.status >= 400);

    // checks
    check(res, {
        'status is 201': (r) => r.status === 201,
        'response time < 500ms': (r) => r.timings.duration <= 500,
    });

    sleep(1); // simulate user think time
}

// generate HTML & JSON report automatically
export function handleSummary(data) {
    return {
        "../../toolsReports/k6/loadTest/POST_loadTest_report.html": htmlReport(data),
        "../../toolsReports/k6/loadTest/POST_loadTest_results.json": JSON.stringify(data, null, 2)
    };
}
