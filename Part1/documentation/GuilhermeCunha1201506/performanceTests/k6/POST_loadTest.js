import http from 'k6/http';
import { check, sleep } from 'k6';
import { Trend, Rate } from 'k6/metrics';
import { SharedArray } from 'k6/data';
import exec from 'k6/execution';
import { htmlReport } from "https://raw.githubusercontent.com/benc-uk/k6-reporter/main/dist/bundle.js";
import papaparse from 'https://cdn.jsdelivr.net/npm/papaparse@5.4.1/papaparse.min.js';

const responseTimeTrend = new Trend('POST_response_time');
const errorRate = new Rate('POST_error_rate');

const dataset = new SharedArray('projects', function () {
    const f = open('./inputCsv/LoadTestPostData.csv');
    return papaparse.parse(f, { header: true }).data;
});

export const options = {
    vus: 20,
    iterations: 40,
    thresholds: {
        'http_reqs': ['count > 40'],
        'POST_response_time': ['p(95)<300', 'p(99)<400', 'avg<200'],
        'POST_error_rate': ['rate<0.01'],
    },
};

const BASE_URL = 'http://localhost:8080';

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

    const iterationIndex = exec.scenario.iterationInTest;
    const row = dataset[iterationIndex % dataset.length];


    const body = JSON.stringify({
        name: row.name,
        deadline: row.deadline,
        budget: Number(row.budget),
        hourlyRate: Number(row.hourlyRate),
        totalEstimatedHours: Number(row.totalEstimatedHours),
        managerUsername: row.managerUsername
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
        'status is 201': (r) => r.status === 201,
        'response time < 500ms': (r) => r.timings.duration <= 500,
    });

    sleep(1);
}

export function handleSummary(data) {
    return {
        "../../toolsReports/k6/loadTest/POST_loadTest_report.html": htmlReport(data),
        "../../toolsReports/k6/loadTest/POST_loadTest_results.json": JSON.stringify(data, null, 2)
    };
}