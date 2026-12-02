package org.salesforce.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;


public class ContactsPage {
    private final Page page;
    private final Locator newContact;
    private final Locator fillFirstName;
    private final Locator fillLastName;
    private final Locator fillEMail;
    private final Locator saveButton;
     


    public ContactsPage(Page page) {
        this.page = page;
        this.newContact = page.getByText("New Contact");
        this.fillFirstName = page.getByPlaceholder("First Name");
        this.fillLastName = page.getByPlaceholder("Last Name");
        this.fillEMail = page.getByLabel("Email");
        this.saveButton = page.getByText("Save");
    }

    public void clickOnNewCOntactFromAccountPage(){
      // Click the 'New' button inside the Contacts related list on the Account page
        newContact.click();
    }


    public void createContactFromAccount(String firstName, String lastName, String email) {
        // Fill Contact fields (Account Name is already auto-populated)
        fillFirstName.fill(firstName);
        fillLastName.fill(lastName);
        fillEMail.fill(email);
        saveButton.click();
    }

    //public boolean isContactDisplayedOnAccount(String lastName) {
       // Locator contactLink = page.getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName(lastName));
       // contactLink.waitFor();
       // return contactLink.isVisible();
   // }
}
