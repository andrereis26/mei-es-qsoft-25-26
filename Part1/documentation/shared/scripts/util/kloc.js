const fs = require('fs');
const path = require('path');
const xml2js = require('xml2js');

// Path to your checkstyle-result.xml
const CHECKSTYLE_FILE = path.resolve(__dirname, '../../../../project/target/checkstyle-result.xml');

// Helper to check if a file is a test file (adjust as needed)
function isTestFile(filePath) {
  // Accept both Unix and Windows paths, and relative paths from checkstyle
  const lower = filePath.toLowerCase();
  if (lower.includes('london') || lower.includes('detroit')) return false;
  return lower.includes('/src/test/') || lower.includes('\\src\\test\\');
}

// Parse XML and count test smells per KLOC
fs.readFile(CHECKSTYLE_FILE, 'utf8', (err, data) => {
  if (err) {
    console.error('Error reading file:', err);
    return;
  }
  xml2js.parseString(data, (err, result) => {
    if (err) {
      console.error('Error parsing XML:', err);
      return;
    }
    let totalTestSmells = 0;
    let totalTestLOC = 0;

    const files = result.checkstyle.file || [];
    files.forEach(fileObj => {
      const filePath = fileObj.$.name;
      if (isTestFile(filePath)) {
        const violations = fileObj.error ? fileObj.error.length : 0;
        totalTestSmells += violations;

        try {
          const loc = fs.readFileSync(filePath, 'utf8').split('\n').length;
          totalTestLOC += loc;
        } catch (e) {
          // File may not exist at the given path, skip
        }
      }
    });

    const kloc = totalTestLOC / 1000;
    const smellsPerKLOC = kloc > 0 ? (totalTestSmells / kloc).toFixed(2) : 0;

    console.log(`Test Smells: ${totalTestSmells}`);
    console.log(`Test LOC: ${totalTestLOC}`);
    console.log(`Test Smells per KLOC: ${smellsPerKLOC}`);
  });
});