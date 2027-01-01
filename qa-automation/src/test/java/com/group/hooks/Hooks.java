package com.group.hooks;

import com.group.config.Config;
import com.group.support.TestContext;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import java.nio.file.Files;
import java.nio.file.Path;

/** Starts a fresh browser for every scenario tagged @ui and closes it afterwards. */
public class Hooks {
    private final TestContext ctx;

    public Hooks(TestContext ctx) {
        this.ctx = ctx;
    }

    @Before("@ui")
    public void startBrowser() {
        ctx.playwright = Playwright.create();
        ctx.browser = ctx.playwright.chromium()
                .launch(new BrowserType.LaunchOptions().setHeadless(Config.HEADLESS));
        ctx.browserContext = ctx.browser.newContext(
                new Browser.NewContextOptions().setViewportSize(1366, 800));
        ctx.browserContext.setDefaultTimeout(Config.TIMEOUT_MS);
        ctx.page = ctx.browserContext.newPage();
    }

    @After("@ui")
    public void stopBrowser(Scenario scenario) throws Exception {
        if (ctx.page != null) {
            byte[] png = ctx.page.screenshot();
            if (scenario.isFailed()) {
                scenario.attach(png, "image/png", "failure screenshot");
            }
            String buildDirectory = System.getProperty("qaAutomation.buildDirectory", "target");
            Path dir = Path.of(buildDirectory, "screenshots");
            Files.createDirectories(dir);
            String file = scenario.getName().replaceAll("[^A-Za-z0-9]+", "_") + ".png";
            Files.write(dir.resolve(file), png);
        }
        if (ctx.browserContext != null) {
            ctx.browserContext.close();
        }
        if (ctx.browser != null) {
            ctx.browser.close();
        }
        if (ctx.playwright != null) {
            ctx.playwright.close();
        }
    }
}
