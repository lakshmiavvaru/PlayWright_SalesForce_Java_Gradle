package org.salesforce.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class AccountsPage {
    public record AccountDetails(String name, String phone, String website) {}

    private final Page page;
    private String createdAccountName;
    private String phone;
    private String website;


    // Locators
    private final Locator newButton;
    private final Locator accountNameInput;
    private final Locator phoneInput;
    private final Locator websiteInput;
    private final Locator saveButton;
    private final Locator accountHeaderTitle;
    private final Locator accountMenuListItem;

    public AccountsPage(Page page) {
        this.page = page;
        //this.newButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("New")).first();
        this.newButton = page.getByText("New", new Page.GetByTextOptions().setExact(true));
        this.accountNameInput = page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Account Name"));
        this.phoneInput = page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Phone"));
        this.websiteInput = page.getByRole(AriaRole.TEXTBOX, new Page.GetByRoleOptions().setName("Website"));
        this.saveButton = page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Save").setExact(true));
        this.accountHeaderTitle = page.locator("lightning-formatted-text[slot='primaryField']");
        this.accountMenuListItem = page.locator("a[title='Accounts']");
    }

    // Navigate directly to the Accounts list view
    public void navigateToAccounts() {
        accountMenuListItem.click();
        newButton.waitFor();
    }

    // Open the New Account modal and submit the form
    public AccountDetails createAccount() {

         String uniqueId = String.valueOf(System.currentTimeMillis());
         createdAccountName = "Playwright Corp " + uniqueId;
         phone = "9" + uniqueId.substring(uniqueId.length() - 9); // 10-digit random phone
         website = "https://corp" + uniqueId + ".example.com";

        newButton.click();
        accountNameInput.fill(createdAccountName);

        if (phone != null && !phone.isEmpty()) {
            phoneInput.fill(phone);
        }
        if (website != null && !website.isEmpty()) {
            websiteInput.fill(website);
        }

        saveButton.click();
        page.waitForURL("**/lightning/r/Account/**/view");
        return new AccountDetails(createdAccountName, phone, website);
    }

    // Retrieve the Account Name shown in the record header after saving
    public String getCreatedAccountName() {
        accountHeaderTitle.waitFor();
        return accountHeaderTitle.textContent().trim();
    }
}
