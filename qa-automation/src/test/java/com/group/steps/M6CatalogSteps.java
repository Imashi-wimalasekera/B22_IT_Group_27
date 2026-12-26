package com.group.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.group.api.ApiClient;
import com.group.config.Config;
import com.group.support.TestContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/** Member 6: Plant Catalog, Plant Details and My Purchases. */
public class M6CatalogSteps {
    private final TestContext ctx;

    public M6CatalogSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    // ------------------------------------------------------------ API (public, no token)

    @When("a guest searches the public catalog for the plant")
    public void guestSearchesPublicCatalog() {
        ctx.lastResponse = ApiClient.get("/api/client/public/plants?search=" + ctx.plantName, null);
    }

    @When("a guest requests the public plant with id {int}")
    public void guestRequestsPlantById(int id) {
        ctx.lastResponse = ApiClient.get("/api/client/public/plants/" + id, null);
    }

    @Then("the first catalog item has the stock status {string}")
    public void firstItemStockStatus(String status) {
        assertEquals(status, ctx.lastResponse.jsonPath().getString("data.content[0].stockStatus"));
    }

    @Then("the first catalog item cannot be bought")
    public void firstItemCannotBeBought() {
        assertEquals(false, ctx.lastResponse.jsonPath().getBoolean("data.content[0].canBuy"));
    }

    // ------------------------------------------------------------ UI

    @When("a guest opens the catalog filtered by the plant name")
    public void guestOpensCatalogFiltered() {
        ctx.page.navigate(Config.BASE_URL + "/client/plants?search=" + ctx.plantName);
    }

    @Then("the catalog card shows the stock badge {string}")
    public void cardShowsBadge(String text) {
        assertThat(card().locator(".badge")).containsText(text);
    }

    @Then("the Buy button on the catalog card is disabled")
    public void buyButtonIsDisabled() {
        assertThat(card().locator("button, a.btn")).isDisabled();
    }

    private Locator card() {
        return ctx.page.locator(".card:has(a)", new Page.LocatorOptions().setHasText(ctx.plantName));
    }
}
