package org.salesforce.tests;

import org.salesforce.base.BaseTest;
import org.salesforce.pages.OpportunityPage;

public class OpportunityTest extends BaseTest {

    OpportunityPage oppPage;

    public void createOpportunityFromAccount() {
        oppPage = new OpportunityPage(page);
        }
}
