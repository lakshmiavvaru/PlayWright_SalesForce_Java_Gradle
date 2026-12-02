package org.salesforce.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import java.util.UUID;



public class ContactsPage {
    public record ContactDetails(String firstName, String lastName, String email) {}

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
        this.fillEMail = page.locator("div.modal-container:visible input[inputmode='email']");
        this.saveButton = page.locator("footer.slds-modal__footer button.cuf-publisherShareButton");

// Alternative role-based locator scoped to the open dialog:
// this.saveButton = page.getByRole(AriaRole.DIALOG).getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Save").setExact(true));

    }

    public void clickOnNewCOntactFromAccountPage(){
      // Click the 'New' button inside the Contacts related list on the Account page
        newContact.click();
    }


    public ContactDetails createContactFromAccount() {
        String uniqueId = UUID.randomUUID().toString().replace("-", "");
        String firstName = "First" + uniqueId.substring(0, 8);
        String lastName = "Last" + uniqueId.substring(8, 16);
        String email = "contact." + uniqueId + "@example.com";

        // Fill Contact fields (Account Name is already auto-populated)
        fillFirstName.fill(firstName);
        fillLastName.fill(lastName);
        fillEMail.fill(email);
        saveButton.click();
        return new ContactDetails(firstName, lastName, email);
    }

    public boolean isAccountAutofilled(String expectedAccountName) {
        return page.getByRole(AriaRole.DIALOG)
            .getByText(expectedAccountName, new Locator.GetByTextOptions().setExact(true))
            .isVisible();
    }

    public boolean isContactDisplayedOnAccount(ContactDetails contactDetails) {
        String fullName = contactDetails.firstName() + " " + contactDetails.lastName();
        Locator contactLink = page.getByRole(
            AriaRole.LINK,
            new Page.GetByRoleOptions().setName(fullName)
        );
        contactLink.waitFor();
        return contactLink.isVisible();
    }
}
