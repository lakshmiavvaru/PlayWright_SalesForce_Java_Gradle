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
        ContactsPage contactsPage = new ContactsPage(page);

        // Save unique Account Name so it can be reused
        createdAccountName = "Playwright Corp " + System.currentTimeMillis();

        // 1. Create the Account
        accountsPage.navigateToAccounts();
        accountsPage.createAccount(createdAccountName, "9876543210", "https://example.com");

        Assert.assertEquals(
            accountsPage.getCreatedAccountName(),
            createdAccountName,
            "Created Account header name should match the entered Account Name"
        );

        // 2. Create a new Contact directly from this Account's page
        String lastName = "Smith_" + System.currentTimeMillis();
        contactsPage.createContactFromAccount("John", lastName, "john.smith@example.com");

        // 3. Verify the Contact is linked to the saved Account
        Assert.assertTrue(
            contactsPage.isContactDisplayedOnAccount(lastName),
            "New Contact should appear under the Account's Contacts related list"
        );
    }
}
