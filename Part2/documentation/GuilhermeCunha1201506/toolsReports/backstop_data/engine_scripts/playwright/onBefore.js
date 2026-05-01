module.exports = async (page, scenario) => {
  const needsAuth = scenario.requireAuthentication === true;

  if (needsAuth) {
    console.log("[AUTH] Logging in…");

    await page.goto("http://localhost:8080/login", {
      waitUntil: "networkidle"
    });

    // Preencher username
    await page.fill("#username", "admin");

    // Preencher password
    await page.fill("#password", "admin");

    // Clicar no botão
    await page.click("button[type='submit']");

    // Esperar redirecionamento pós-login
    await page.waitForLoadState("networkidle");
    await page.waitForTimeout(600);
  }

  // Ir para a página do cenário após login
  await page.goto(scenario.url, { waitUntil: "networkidle" });
  await page.waitForTimeout(500);
};
