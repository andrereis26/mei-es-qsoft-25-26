const { ChartJSNodeCanvas } = require('chartjs-node-canvas');
const fs = require('fs');
const readline = require('readline');
const path = require('path');

// Usage: node degradationPoint.js <filePath> <targetUrlSubstring> <degradationThresholdPercent> <secondsToIgnore> <windowMs> [baseline]
if (process.argv.length < 6) {
    console.error('Usage: node degradationPoint.js <filePath> <targetUrlSubstring> <degradationThresholdPercent> <secondsToIgnore> <windowMs> [baseline]');
    process.exit(1);
}
const FILE_PATH = process.argv[2];
const TARGET_URL_SUBSTRING = process.argv[3];
const DEGRADATION_THRESHOLD_PERCENT = parseFloat(process.argv[4]);
const SECONDS_TO_IGNORE = parseFloat(process.argv[5]);
const WINDOW_SECONDS = parseInt(process.argv[6]);
const BASELINE_PARAM = process.argv.length > 7 ? parseFloat(process.argv[7]) : null;

if (isNaN(DEGRADATION_THRESHOLD_PERCENT) || isNaN(SECONDS_TO_IGNORE) || isNaN(WINDOW_SECONDS) || (BASELINE_PARAM !== null && isNaN(BASELINE_PARAM))) {
    console.error('Error: degradationThresholdPercent, secondsToIgnore, windowMs, and baseline (if provided) must be numbers.');
    process.exit(1);
}

let points = [];

async function main() {
    const rl = readline.createInterface({
        input: fs.createReadStream(FILE_PATH),
        crlfDelay: Infinity
    });

    let testStartTime = null;
    for await (const line of rl) {
        if (!line.trim()) continue;
        try {
            const obj = JSON.parse(line);
            if (obj.type !== 'Point') continue;
            if (obj.metric !== 'http_req_duration') continue;

            const url = obj.data.tags.url || '';
            if (!url.includes(TARGET_URL_SUBSTRING)) continue;

            const t = new Date(obj.data.time).getTime();
            if (testStartTime === null) testStartTime = t;
            // Skip samples within the ignore window
            if ((t - testStartTime) < SECONDS_TO_IGNORE * 1000) continue;
            const v = obj.data.value;
            points.push({ t, v });
        } catch (e) {
            // skip invalid JSON
            console.error('Error parsing JSON:', e);
        }
    }

    // Sort points by time
    points.sort((a, b) => a.t - b.t);
    if (points.length === 0) {
        console.log('No matching points found!');
        process.exit(0);
    }

    // Use provided baseline or calculate from all post-ignore data
    const baseline = BASELINE_PARAM !== null ? BASELINE_PARAM : (points.reduce((sum, p) => sum + p.v, 0) / points.length);

    // Group data into windows and plot average response time per window
    let windowStart = points[0].t;
    let windowValues = [];
    let windowAverages = [];
    let degradationData = [];

    for (const p of points) {
        if (p.t - windowStart > WINDOW_SECONDS * 1000) {
            const avg = windowValues.reduce((a, b) => a + b, 0) / windowValues.length;
            windowAverages.push({ time: new Date(windowStart).toISOString(), avg });
            windowStart = p.t;
            windowValues = [];
        }
        windowValues.push(p.v);
    }
    // Add last window
    if (windowValues.length > 0) {
        const avg = windowValues.reduce((a, b) => a + b, 0) / windowValues.length;
        windowAverages.push({ time: new Date(windowStart).toISOString(), avg });
    }

    // degradation analysis
    for (const w of windowAverages) {
        const degradation = ((w.avg - baseline) / baseline) * 100;
        degradationData.push(degradation); // collect value for graph

        if (degradation >= DEGRADATION_THRESHOLD_PERCENT) {
            console.log(`Window starting at ${w.time}: avg response time ${w.avg.toFixed(2)} ms (${degradation.toFixed(2)}% relative to baseline)`);
        }
    }

    // Prepare data for chart
    const width = 900;
    const height = 400;
    const chartJSNodeCanvas = new ChartJSNodeCanvas({ width, height });
    const labels = windowAverages.map(w => w.time);
    const data = windowAverages.map(w => w.avg);
    const baselineData = Array(windowAverages.length).fill(baseline);
    const config = {
        type: 'line',
        data: {
            labels: labels,
            datasets: [
                {
                    label: 'Window Avg Response Time (ms)',
                    data: data,
                    borderColor: 'rgba(75, 192, 192, 1)',
                    backgroundColor: 'rgba(75, 192, 192, 0.2)',
                    fill: false,
                    tension: 0.1
                },
                {
                    label: `Baseline (${baseline} ms)`,
                    data: baselineData,
                    borderColor: 'rgba(255, 99, 132, 1)',
                    backgroundColor: 'rgba(255, 99, 132, 0.2)',
                    fill: false,
                    borderDash: [10, 5],
                    pointRadius: 0,
                    tension: 0
                }
            ]
        },
        options: {
            scales: {
                x: {
                    title: { display: true, text: 'Window Start Time' },
                    ticks: { maxTicksLimit: 20 }
                },
                y: {
                    title: { display: true, text: 'Avg Response Time (ms)' }
                }
            },
            plugins: {
                title: {
                    display: true,
                    text: 'Response Time and Baseline Over Time'
                }
            }
        }
    };
    const outputFile = path.join(process.cwd(), './degradation_graph.png');
    const image = await chartJSNodeCanvas.renderToBuffer(config);
    require('fs').writeFileSync(outputFile, image);
    console.log(`PNG graph saved to: ${outputFile}`);


    // Generate PNG graph for degradation percentage
    const configDegradation = {
        type: 'line',
        data: {
            labels: labels,
            datasets: [
                {
                    label: 'Degradation (%)',
                    data: degradationData,
                    borderColor: 'rgba(255, 99, 132, 1)',
                    backgroundColor: 'rgba(255, 99, 132, 0.2)',
                    fill: false,
                    tension: 0.1
                },
                {
                    label: `Threshold ${DEGRADATION_THRESHOLD_PERCENT} (%)`,
                    data: Array(labels.length).fill(DEGRADATION_THRESHOLD_PERCENT),
                    borderColor: 'rgba(54, 162, 235, 1)',
                    backgroundColor: 'rgba(54, 162, 235, 0.2)',
                    fill: false,
                    borderDash: [10, 5],
                    pointRadius: 0,
                    tension: 0
                }
            ]
        },
        options: {
            scales: {
                x: {
                    title: { display: true, text: 'Window Start Time' },
                    ticks: { maxTicksLimit: 20 }
                },
                y: {
                    title: { display: true, text: 'Degradation (%)' }
                }
            },
            plugins: {
                title: {
                    display: true,
                    text: 'Degradation Over Time'
                }
            }
        }
    };
    const outputFileDegradation = path.join(process.cwd(), './degradation_percent_graph.png');
    const imageDegradation = await chartJSNodeCanvas.renderToBuffer(configDegradation);
    require('fs').writeFileSync(outputFileDegradation, imageDegradation);
    console.log(`PNG graph of degradation percentage saved to: ${outputFileDegradation}`);
}

main();
