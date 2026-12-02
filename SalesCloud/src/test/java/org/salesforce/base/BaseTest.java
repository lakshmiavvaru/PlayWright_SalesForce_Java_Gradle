package org.salesforce.base;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

import java.nio.file.Paths;
import java.util.List;

import org.salesforce.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public class BaseTest {
    protected Playwright playwright;
    protected BrowserContext context;
    protected Page page;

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

    @AfterMethod
    public void tearDown() {
        if (context != null) {
            context.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }
}
