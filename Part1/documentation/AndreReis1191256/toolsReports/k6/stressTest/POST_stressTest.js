import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate, Counter } from 'k6/metrics';
import { SharedArray } from 'k6/data';
import { htmlReport } from "https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js";
import papaparse from 'https://cdn.jsdelivr.net/npm/papaparse@5.4.1/papaparse.min.js';

const responseTimeTrend = new Trend('POST_response_time');
const errorRate = new Rate('POST_error_rate');


// load CSV dataset once
const dataset = new SharedArray('worklogs', function () {
    const f = open('../csvData/POST_data.csv');
    return papaparse.parse(f, { header: false }).data; // rows
});

export const options = {
    stages: [
        // ramp-up in 20 small steps (30s total)
        { duration: '1.5s', target: 10 },
        { duration: '1.5s', target: 20 },
        { duration: '1.5s', target: 30 },
        { duration: '1.5s', target: 40 },
        { duration: '1.5s', target: 50 },
        { duration: '1.5s', target: 60 },
        { duration: '1.5s', target: 70 },
        { duration: '1.5s', target: 80 },
        { duration: '1.5s', target: 90 },
        { duration: '1.5s', target: 100 },
        { duration: '1.5s', target: 110 },
        { duration: '1.5s', target: 120 },
        { duration: '1.5s', target: 130 },
        { duration: '1.5s', target: 140 },
        { duration: '1.5s', target: 150 },
        { duration: '1.5s', target: 160 },
        { duration: '1.5s', target: 170 },
        { duration: '1.5s', target: 180 },
        { duration: '1.5s', target: 190 },
        { duration: '1.5s', target: 200 },

        { duration: '2m', target: 200 }, // hold 200 VUs steady for 2 minutes

        { duration: '30s', target: 0 }, // ramp-down gracefully
    ],

    thresholds: {
        'POST_response_time': [
            'p(95)<2000', // maximum allowed latency ≤ 2000 ms
        ],
        'POST_error_rate': [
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

    const latency = res.timings.duration;
    responseTimeTrend.add(latency);
    errorRate.add(res.status >= 400);

    // checks
    check(res, {
        'status is 201': (r) => r.status === 201, 
        'response time < 2000ms': (r) => r.timings.duration <= 2000,
    });

    sleep(1); // simulate user think time
}

// generate HTML & JSON report automatically
export function handleSummary(data) {
    return {
        "../../toolsReports/k6/stressTest/POST_stressTest_report.html": htmlReport(data),
        "../../toolsReports/k6/stressTest/POST_stressTest_results.json": JSON.stringify(data, null, 2)
    };
}
