package org.salesforce.tests;

import org.salesforce.base.BaseTest;
import org.salesforce.pages.AccountsPage;
import org.salesforce.pages.ContactsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class AccountsTest extends BaseTest {
    private String createdAccountName;

    @Test
    public void verifyCreateAccountAndContact() {
        AccountsPage accountsPage = new AccountsPage(page);
        // Save unique Account Name so it can be reused
        createdAccountName = "Playwright Corp " + System.currentTimeMillis();

        // 1. Create the Account
        accountsPage.navigateToAccounts();
        accountsPage.createAccount();

        Assert.assertEquals(
            accountsPage.getCreatedAccountName(),
            createdAccountName,
            "Created Account header name should match the entered Account Name"
        );
    }
}
