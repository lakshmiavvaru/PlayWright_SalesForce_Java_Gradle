package org.salesforce.base;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.Tracing;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.salesforce.utils.ConfigReader;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

@Listeners(org.salesforce.utils.TestListener.class)
public class BaseTest {
    protected Playwright playwright;
    protected BrowserContext context;
    protected Page page;

    // 1. Expose Page for TestListener (ExtentReports screenshot capture)
    public Page getPage() {
        return this.page;
    }

    @BeforeMethod
    public void setUp() {
        playwright = Playwright.create();

        // Uses a persistent user data directory so Salesforce's device verification cookie is saved across runs
        context = playwright.chromium().launchPersistentContext(
            Paths.get(System.getProperty("user.dir"), "sf-chrome-profile"),
            new BrowserType.LaunchPersistentContextOptions()
                .setChannel("chrome")
                .setHeadless(false)
                .setSlowMo(500)
                .setArgs(List.of(
                    "--disable-ipv6",
                    "--disable-session-crashed-bubble",
                    "--hide-crash-restore-bubble"
                ))
        );

        // 2. Start Playwright Tracing right after context creation
        context.tracing().start(new Tracing.StartOptions()
            .setScreenshots(true)
            .setSnapshots(true)
            .setSources(true));

        List<Page> pages = context.pages();
        page = pages.isEmpty() ? context.newPage() : pages.get(pages.size() - 1);
        for (int i = 0; i < pages.size() - 1; i++) {
            pages.get(i).close();
        }

        page = context.pages().isEmpty() ? context.newPage() : context.pages().get(0);

        page.navigate(ConfigReader.get("salesforce.baseUrl"));

        // If the persistent profile still has an active Lightning session, skip the login form
        if (!page.url().contains("lightning")) {
            if (page.getByText("Log In with Username").isVisible()) {
                page.getByText("Log In with Username").click();
            }
            page.locator("#username").fill(ConfigReader.get("app.username"));
            if (!page.locator("#password").isVisible()) {
                page.locator("#Login").click();
            }
            page.locator("#password").fill(ConfigReader.get("app.password"));
            page.locator("#Login").click();
        }
        page.waitForURL("**/lightning/**");
        Assert.assertTrue(
            page.url().contains("lightning"),
            "The browser should log directly into Salesforce Lightning Home"
        );
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        try {
            if (context != null) {
                // Stop tracing BEFORE closing context (saves trace only on failure)
                if (result.getStatus() == ITestResult.FAILURE) {
                    String safeName = result.getMethod().getMethodName().replaceAll("[^A-Za-z0-9._-]", "_");
                    Path tracePath = Paths.get(System.getProperty("user.dir"), "reports", "traces", safeName + "_trace.zip");
                    context.tracing().stop(new Tracing.StopOptions().setPath(tracePath));
                } else {
                    context.tracing().stop();
                }
                context.close();
            }
        } finally {
            if (playwright != null) {
                playwright.close();
            }
        }
    }
}


    // ... keep your existing writeFailureReport() and logReportError() methods below ...
