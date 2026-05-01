const fs = require('fs');

module.exports = async (page, scenario, vp) => {
  // Navigate to login and perform basic authentication using test credentials.
  // NOTE: Credentials may need to be adjusted depending on the test environment.
  const loginUrl = 'http://localhost:8081/login';
  const settingsUrl = 'http://localhost:8081/account/settings';
  try {
    await page.goto(loginUrl);
    await page.waitForSelector('#username, input[name="username"]', { timeout: 5000 });
    // Fill username+password (default JHipster test accounts: 'user'/'user' or 'admin'/'admin')
    const usernameSelector = '#username, input[name="username"]';
    const passwordSelector = '#password, input[name="password"]';
    await page.type(usernameSelector, process.env.BACKSTOP_USERNAME || 'user');
    await page.type(passwordSelector, process.env.BACKSTOP_PASSWORD || 'user');
    // Submit the login form: either use button[type="submit"] or form submit
    await page.click('button[type="submit"]');
    await page.waitForNavigation({ waitUntil: 'networkidle0', timeout: 10000 }).catch(() => {});
    // After login navigate to settings
    await page.goto(settingsUrl);
    await page.waitForSelector('#settings-title, h2#settings-title', { timeout: 5000 });
  } catch (err) {
    console.warn('loginToSettings script: failed to fully login; continuing with the best-effort approach.', err.message);
  }
};
