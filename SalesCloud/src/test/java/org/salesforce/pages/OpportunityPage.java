package org.salesforce.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class OpportunityPage {

    public record OpportunityDetails(String name, String amount, String closeDate) {}

    private final Page page;

    // Locators
    private final Locator newOpportunityButton;
    private final Locator opportunityDialog;
    private final Locator opportunityNameInput;
    private final Locator amountInput;
    private final Locator closeDateInput;
    private final Locator stageCombobox;
    private final Locator saveButton;
    private final Locator closedWonText;
    private final Locator moveStage;

    public OpportunityPage(Page page) {
        this.page = page;

        this.newOpportunityButton = page.getByRole(AriaRole.BUTTON,new Page.GetByRoleOptions().setName("New Opportunity").setExact(true));
        this.opportunityDialog = page.getByRole(AriaRole.DIALOG);
        this.opportunityNameInput = opportunityDialog.getByRole(AriaRole.TEXTBOX,new Locator.GetByRoleOptions().setName("Opportunity Name"));
        this.amountInput = opportunityDialog.getByRole(AriaRole.TEXTBOX,new Locator.GetByRoleOptions().setName("Amount"));
        this.closeDateInput = opportunityDialog.getByRole(AriaRole.TEXTBOX,new Locator.GetByRoleOptions().setName("Close Date"));
        this.stageCombobox = opportunityDialog.getByRole(AriaRole.COMBOBOX,new Locator.GetByRoleOptions().setName("Stage"));
        this.saveButton = opportunityDialog.locator("footer.slds-modal__footer button.cuf-publisherShareButton");
        this.closedWonText = page.getByText("Closed Won", new Page.GetByTextOptions().setExact(true));
        this.moveStage = page.getByText("Mark Stage as Complete");
    }

    public OpportunityDetails createFromAccount(String expectedAccountName) {

        newOpportunityButton.click();
        Locator accountName = opportunityDialog.getByText(expectedAccountName,new Locator.GetByTextOptions().setExact(true));
        accountName.waitFor();
        String uniqueId = UUID.randomUUID().toString().replace("-", "");
        String name = "Playwright Opportunity " + uniqueId.substring(0, 12);
        String amount = "10000";
        String closeDate = LocalDate.now().plusDays(30).format(DateTimeFormatter.ofPattern("M/d/yyyy"));
        opportunityNameInput.fill(name);
        amountInput.fill(amount);
        closeDateInput.fill(closeDate);
        stageCombobox.click();
        selectStageOption("Qualify");
        saveButton.click();
        String createdMessage = "Opportunity \"" + name + "\" was created.";
        Locator opportunityLink = page.getByRole(AriaRole.LINK,new Page.GetByRoleOptions().setName(createdMessage).setExact(true));
        opportunityLink.waitFor();
        opportunityLink.click();
        page.waitForURL("**/lightning/r/Opportunity/**/view");
        return new OpportunityDetails(name, amount, closeDate);
    }

    public void moveStage(){
        moveStage.click();
    }
    public void moveToClosedWon() {

        page.getByRole(AriaRole.BUTTON,new Page.GetByRoleOptions().setName("Edit").setExact(true)).first().click();
        stageCombobox.click();
        selectStageOption("Closed Won");
        opportunityDialog.getByRole(AriaRole.BUTTON,new Locator.GetByRoleOptions().setName("Save").setExact(true)).click();
        closedWonText.waitFor();
    }

    private void selectStageOption(String stageName) {
        page.locator(".uiMenuList--default:visible").getByText(stageName,new Locator.GetByTextOptions().setExact(true)).click();
    }

    public boolean isAccountLinked(String expectedAccountName) {
        return page.getByRole(AriaRole.LINK,new Page.GetByRoleOptions().setName(expectedAccountName).setExact(true)).isVisible();
    }

    public boolean isClosedWon() {
        return closedWonText.isVisible();
    }

    

}