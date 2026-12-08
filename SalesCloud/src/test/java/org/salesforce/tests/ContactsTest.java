package org.salesforce.tests;

import org.salesforce.base.BaseTest;
import org.salesforce.pages.ContactsPage;
import org.testng.annotations.Test;

public class ContactsTest  extends BaseTest {

    ContactsPage contactsPage;
    @Test
    public void createContact(){
        contactsPage = new ContactsPage(page);

        contactsPage.clickOnNewCOntactFromAccountPage();
        ContactsPage.ContactDetails contactDetails = contactsPage.createContactFromAccount();
    }   
    
    // @Test 
    // public void validateContactNameMandatoryField(){
    //    contactsPage.clickOnNewCOntactFromAccountPage(); 
    //    contactsPage.createNewContactFromContactPage();
    
    // }
}
