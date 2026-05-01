const fs = require('fs');
const path = require('path');

// Directory containing the axe report JSON file
const reportDir = path.join(__dirname, '..', 'documentation', 'shared', 'toolsReports', 'axe-cli');

// Automatically detect the JSON file inside the directory
const jsonFile = fs.readdirSync(reportDir).find(f => f.endsWith('.json'));

if (!jsonFile) {
  throw new Error('No JSON file found in axe-cli directory');
}

const inputPath = path.join(reportDir, jsonFile);

// Output HTML file path
const outputPath = path.join(__dirname, '..', 'documentation', 'shared', 'toolsReports', 'axe-cli', 'axe-summary.html');

// Read and parse the axe report
const axeReport = JSON.parse(fs.readFileSync(inputPath, 'utf8'));
const issues = axeReport.allIssues || [];

// Helper: extract WCAG information from tags
function extractWCAG(tags = []) {
  let level = null;
  let criteria = [];

  tags.forEach(tag => {
    if (/^wcag2(a|aa|aaa)$/.test(tag)) {
      if (tag === 'wcag2a') level = 'WCAG 2.1 Level A';
      if (tag === 'wcag2aa') level = 'WCAG 2.1 Level AA';
      if (tag === 'wcag2aaa') level = 'WCAG 2.1 Level AAA';
    }

    if (/^wcag\d{3}$/.test(tag)) {
      const parts = tag.replace('wcag', '').split('');
      const sc = `${parts[0]}.${parts[1]}.${parts[2]}`;
      criteria.push(sc);
    }
  });

  return {
    level: level || 'N/A',
    criteria: criteria.length ? criteria.join(', ') : 'N/A',
  };
}

// Clean and format multiline summary text
function formatSummary(summary) {
  if (!summary) return 'N/A';

  const lines = summary
    .replace(/\\n/g, '\n') // convert literal \n into actual newlines
    .split('\n')
    .map(l => l.trim())
    .filter(l => l.length > 0);

  // Single-line? Just return text
  if (lines.length <= 1) {
    return lines[0];
  }

  // Multi-line? Wrap in bullet list
  return `
    <ul>
      ${lines.map(l => `<li>${escapeHtml(l)}</li>`).join('')}
    </ul>
  `;
}

// Escape HTML special chars
function escapeHtml(str) {
  return str.replace(
    /[&<>"]/g,
    char =>
      ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
      })[char],
  );
}

// Group issues by ruleId
const grouped = {};
issues.forEach(issue => {
  if (!grouped[issue.ruleId]) grouped[issue.ruleId] = [];
  grouped[issue.ruleId].push(issue);
});

// Build HTML summary
let html = `
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Axe Report Summary</title>
  <style>
    body { font-family: Arial, sans-serif; margin: 2em; }
    h1 { color: #2557a7; }
    table { border-collapse: collapse; width: 100%; margin-bottom: 2em; }
    th, td { border: 1px solid #ccc; padding: 0.5em; }
    th { background: #f0f0f0; }
    .critical { color: #b30000; }
    .serious { color: #e67e22; }
    .moderate { color: #2980b9; }
    .minor { color: #27ae60; }
    ul { margin: 0; padding-left: 1.2em; }
  </style>
</head>
<body>
  <h1>Axe DevTools Accessibility Summary</h1>
  <p>Total issues: <strong>${issues.length}</strong></p>
  <table>
    <thead>
      <tr>
        <th>Rule</th>
        <th>Description</th>
        <th>Impact</th>
        <th>Occurrences</th>
        <th>WCAG Level</th>
        <th>WCAG Criteria</th>
        <th>Selectors</th>
        <th>Summary</th>
      </tr>
    </thead>
    <tbody>
`;

for (const [ruleId, ruleIssues] of Object.entries(grouped)) {
  const first = ruleIssues[0];
  const wcag = extractWCAG(first.tags);
  const summaryHtml = formatSummary(first.summary);

  html += `
    <tr>
      <td>${ruleId}</td>
      <td>${escapeHtml(first.description)}</td>
      <td class="${first.impact}">${first.impact}</td>
      <td>${ruleIssues.length}</td>
      <td>${wcag.level}</td>
      <td>${wcag.criteria}</td>
      <td>
        <ul>
          ${ruleIssues.map(i => `<li>${i.selector.join(', ')}</li>`).join('')}
        </ul>
      </td>
      <td>${summaryHtml}</td>
    </tr>
  `;
}

html += `
    </tbody>
  </table>
</body>
</html>
`;

// Write the HTML file
fs.writeFileSync(outputPath, html, 'utf8');
console.log(`Summary written to ${outputPath}`);
