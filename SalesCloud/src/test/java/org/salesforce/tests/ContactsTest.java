package org.salesforce.tests;

import org.salesforce.base.BaseTest;
import org.salesforce.pages.ContactsPage;
import org.testng.annotations.Test;

public class ContactsTest  extends BaseTest {

    @Test
    public void createContact(){
        ContactsPage contactsPage = new ContactsPage(page);

        contactsPage.clickOnNewCOntactFromAccountPage();
        ContactsPage.ContactDetails contactDetails = contactsPage.createContactFromAccount();
    }    
}
