package org.salesforce.tests;

import org.salesforce.base.BaseTest;
import org.salesforce.pages.ContactsPage;
import org.testng.annotations.Test;

public class ContactsTest  extends BaseTest {

    @Test
    public static void createContact(ContactsTest contactsTest){
        ContactsPage contactsPage = new ContactsPage(contactsTest.page);

        contactsTest.page.navigate("https://customer-business-9216.lightning.force.com/lightning/r/Account/001kO000001gGMLQA2/view");
        contactsPage.clickOnNewCOntactFromAccountPage();
        contactsPage.createContactFromAccount("first1","last1","email1@gmail.com");
    }    
}
