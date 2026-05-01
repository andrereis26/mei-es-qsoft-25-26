const fs = require('fs');
const readline = require('readline');
const { ChartJSNodeCanvas } = require('chartjs-node-canvas');
const path = require('path');


// Get file path, target URL substring, variation threshold, and seconds to ignore from command-line arguments
if (process.argv.length < 6) {
    console.error('Usage: node stableVariation.js <filePath> <targetUrlSubstring> <variationThreshold> <secondsToIgnore>');
    process.exit(1);
}
const FILE_PATH = process.argv[2];
const TARGET_URL_SUBSTRING = process.argv[3];
const VARIATION_THRESHOLD = parseFloat(process.argv[4]);
const SECONDS_TO_IGNORE = parseFloat(process.argv[5]);
const WINDOW_SECONDS = parseFloat(process.argv[6]);
const BASELINE_WINDOW = parseFloat(process.argv[7]);

if (isNaN(VARIATION_THRESHOLD)) {
    console.error('Error: variationThreshold must be a number (e.g., 0.10 for 10%)');
    process.exit(1);
}
if (isNaN(SECONDS_TO_IGNORE)) {
    console.error('Error: secondsToIgnore must be a number (e.g., 60 for 1 minute)');
    process.exit(1);
}
if (isNaN(WINDOW_SECONDS)) {
    console.error('Error: windowMs must be a number (e.g., 10000 for 10 seconds)');
    process.exit(1);
}
if (isNaN(BASELINE_WINDOW)) {
    console.error('Error: baselineWindow must be a number (e.g., 20000 for 20 seconds)');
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
            console.error('Error parsing JSON:', e);
            // skip invalid JSON
        }
    }

    // Sort points by time
    points.sort((a, b) => a.t - b.t);
    if (points.length === 0) {
        console.log('No matching points found!');
        process.exit(0);
    }

    // Baseline average from first X seconds
    const filtered = points.filter(p => (p.t - points[0].t) < BASELINE_WINDOW * 1000);
    const baseline = filtered.reduce((sum, p) => sum + p.v, 0) / filtered.length;

    // Group into time windows
    let windowStart = points[0].t;
    let windowValues = [];
    let windowAverages = [];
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

    // Variation analysis
    console.log('--- Response Time Stability ---');
    console.log(`Baseline: ${baseline.toFixed(2)} ms\n`);

    for (const w of windowAverages) {
        const variation = ((w.avg - baseline) / baseline) * 100;
        const stable = Math.abs(variation) <= VARIATION_THRESHOLD;
        console.log(`${w.time}  Avg: ${w.avg.toFixed(2)} ms  Variation: ${variation.toFixed(2)}%  ${stable ? '✅ Stable' : '⚠️ Unstable'}`);
    }

    // generate graphs
    const width = 900;
    const height = 400;
    const chartJSNodeCanvas = new ChartJSNodeCanvas({ width, height });
    const labels = windowAverages.map(w => w.time);

    // generate PNG graph for window average response times
    // const data = windowAverages.map(w => w.avg);
    // const config = {
    //     type: 'line',
    //     data: {
    //         labels: labels,
    //         datasets: [{
    //             label: 'Window Avg Response Time (ms)',
    //             data: data,
    //             borderColor: 'rgba(75, 192, 192, 1)',
    //             backgroundColor: 'rgba(75, 192, 192, 0.2)',
    //             fill: false,
    //             tension: 0.1
    //         }]
    //     },
    //     options: {
    //         scales: {
    //             x: {
    //                 title: { display: true, text: 'Window Start Time' },
    //                 ticks: { maxTicksLimit: 20 }
    //             },
    //             y: {
    //                 title: { display: true, text: 'Avg Response Time (ms)' }
    //             }
    //         },
    //         plugins: {
    //             title: {
    //                 display: true,
    //                 text: 'Response Time Stability Over Time'
    //             }
    //         }
    //     }
    // };
    // const outputFile = path.join(process.cwd(), './response_time_stability.png');
    // const image = await chartJSNodeCanvas.renderToBuffer(config);
    // require('fs').writeFileSync(outputFile, image);
    // console.log(`PNG graph saved to: ${outputFile}`);

    // generate PNG graph for variation values
    const variationData = windowAverages.map(w => ((w.avg - baseline) / baseline) * 100);
    const configVariation = {
        type: 'line',
        data: {
            labels: labels,
            datasets: [{
                label: 'Window Variation (%)',
                data: variationData,
                borderColor: 'rgba(255, 99, 132, 1)',
                backgroundColor: 'rgba(255, 99, 132, 0.2)',
                fill: false,
                tension: 0.1
            }]
        },
        options: {
            scales: {
                x: {
                    title: { display: true, text: 'Window Start Time' },
                    ticks: { maxTicksLimit: 20 }
                },
                y: {
                    title: { display: true, text: 'Variation (%)' }
                }
            },
            plugins: {
                title: {
                    display: true,
                    text: 'Response Time Variation Over Time'
                }
            }
        }
    };
    const outputFileVariation = path.join(process.cwd(), './response_time_variation.png');
    const imageVariation = await chartJSNodeCanvas.renderToBuffer(configVariation);
    require('fs').writeFileSync(outputFileVariation, imageVariation);
    console.log(`PNG graph saved to: ${outputFileVariation}`);
}

main();
