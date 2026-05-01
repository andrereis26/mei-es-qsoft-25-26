module.exports = async (page, scenario, vp) => {
  const loginUrl = 'http://localhost:8081/login';
  const settingsUrl = 'http://localhost:8081/account/settings';
  try {
    await page.goto(loginUrl);
    await page.waitForSelector('#username, input[name="username"]', { timeout: 5000 });
    const usernameSelector = '#username, input[name="username"]';
    const passwordSelector = '#password, input[name="password"]';
    await page.fill(usernameSelector, process.env.BACKSTOP_USERNAME || 'user');
    await page.fill(passwordSelector, process.env.BACKSTOP_PASSWORD || 'user');
    await page.click('button[type="submit"]');
    await page.waitForLoadState('networkidle');
    await page.goto(settingsUrl);
    await page.waitForSelector('#settings-title, h2#settings-title', { timeout: 5000 });
  } catch (err) {
    console.warn('playwright loginToSettings script failed to login:', err.message);
  }
};
