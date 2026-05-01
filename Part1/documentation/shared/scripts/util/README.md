# Scripts
This project contains utility scripts to assist in code analysis and metrics calculation.

# Setup
Install dependencies:

```bash
npm i
```


## KLOC Counter
This script calculates the total lines of code (LOC) and the number of test smells in test files based on a Checkstyle XML report.
Run the script:

```bash
node kloc.js
```

## Stable Variation Calculator
This script calculates the stable variation percentage of response times from a JSON file. (use K6 to generate the JSON file)
Arguments:
- `<filePath>`: Path to the JSON file containing response time data.
- `<targetUrlSubstring>`: Substring to identify the target URL in the JSON data.
- `<variationThreshold>`: Threshold percentage to determine stability (in percentage form, e.g., 10 for 10%).
- `<secondsToIgnore>`: Number of initial seconds to ignore in the calculation (to skip the ramp-up period, if wanted).
- `<window>`: Window size in seconds for calculating average response times. (Basically group data points in windows of this size to calculate averages)
- `<baselineWindow>`: A value in seconds to calculate the baseline average response time from the start of the test. (e.g., 20 means the average response time from the first 20 seconds will be used as baseline)
Run the script:
```bash
node stableVariation.js <filePath> <targetUrlSubstring> <variationThreshold> <secondsToIgnore> <window> <baselineWindow>
```

Example:
```bash
node stableVariation.js /home/lof/Documents/facu/QSOFT20252026_202/Part1/documentation/AndreReis1191256/toolsReports/k6/soakTest/GET_soakTest_rawData.json /api/work-logs 10 20 10 20
```

## Degradation Point Calculator
This script calculates the degradation point of response times from a JSON file. (use K6 to generate the JSON file)
Arguments:
- `<filePath>`: Path to the JSON file containing response time data.
- `<targetUrlSubstring>`: Substring to identify the target URL in the JSON data.
- `<degradationThresholdPercent>`: Threshold percentage increase to identify degradation (e.g., 200 for 200%).
- `<secondsToIgnore>`: Number of initial seconds to ignore in the calculation (to skip the ramp-up period, if wanted).
- `<window>`: Window size in seconds for calculating average response times. (Basically group data points in windows of this size to calculate averages)
- `<baseline>`: Baseline value to compare against (e.g., 80 for 80ms). Recommended to use the average response time during a stable period (like from a load or soak test).
Run the script:
```bash
node degradationPoint.js <filePath> <targetUrlSubstring> <degradationThresholdPercent> <secondsToIgnore> <window> <baseline>
```

Example:
```bash
node degradationPoint.js /home/lof/Documents/facu/QSOFT20252026_202/Part1/documentation/AndreReis1191256/toolsReports/k6/stressTest/GET_stressTest_rawData.json /api/work-logs 200 0 10 80
```