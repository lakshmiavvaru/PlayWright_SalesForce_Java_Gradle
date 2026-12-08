package org.salesforce.tests;

import org.salesforce.base.BaseTest;
import org.salesforce.pages.AccountsPage;
import org.salesforce.pages.ContactsPage;
import org.salesforce.pages.OpportunityPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class e2eTest extends BaseTest {

    @Test
    public void verifye2eFlowOfAccountAndContactAndOppCreation() {
        AccountsPage accountsPage = new AccountsPage(page);
        ContactsPage contactsPage = new ContactsPage(page);
        OpportunityPage opportunityPage = new OpportunityPage(page);

        // 1. Create the Account
        accountsPage.navigateToAccounts();
        AccountsPage.AccountDetails accountDetails = accountsPage.createAccount();

        Assert.assertEquals(
            accountsPage.getCreatedAccountName(),
            accountDetails.name(),
            "Created Account header name should match the entered Account Name"
        );

        contactsPage.clickOnNewCOntactFromAccountPage();
        Assert.assertTrue(
            contactsPage.isAccountAutofilled(accountDetails.name()),
            "The new Contact form should have the created Account prefilled"
        );

        ContactsPage.ContactDetails contactDetails = contactsPage.createContactFromAccount();
        Assert.assertTrue(
            contactsPage.isContactDisplayedOnAccount(contactDetails),
            "The new Contact should be displayed on the Account"
        );

        OpportunityPage.OpportunityDetails opportunityDetails = 
        opportunityPage.createFromAccount(accountDetails.name());
    }
}
