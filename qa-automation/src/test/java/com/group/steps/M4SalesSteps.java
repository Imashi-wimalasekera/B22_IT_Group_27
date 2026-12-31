package com.group.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.group.api.ApiClient;
import com.group.config.Config;
import com.group.pages.BuyPlantPage;
import com.group.pages.SellPlantPage;
import com.group.support.Data;
import com.group.support.TestContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Pattern;

/** Member 4 (225106R): Sales Management (SRS 6.5) and Buy Plant (SRS 7.5). */
public class M4SalesSteps {
    private final TestContext ctx;

    // Values only Member 4 steps need. Cucumber creates a new instance for every scenario.
    private int saleId;
    private String secondPlantName;
    private int secondPlantId;

    public M4SalesSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    // ================================================================ API

    @When("the admin sells {int} of the plant")
    public void theAdminSells(int quantity) {
        ctx.lastResponse = ApiClient.post("/api/admin/sales",
                Map.of("plantId", ctx.plantId, "quantity", quantity), ctx.adminToken());
    }

    @When("the client buys {int} of the plant")
    public void theClientBuys(int quantity) {
        ctx.lastResponse = ApiClient.post("/api/client/purchases",
                Map.of("plantId", ctx.plantId, "quantity", quantity), ctx.clientToken());
    }

    @When("a guest tries to buy {int} of the plant without a token")
    public void aGuestTriesToBuy(int quantity) {
        ctx.lastResponse = ApiClient.post("/api/client/purchases",
                Map.of("plantId", ctx.plantId, "quantity", quantity), null);
    }

    @Given("the admin has sold {int} of the plant")
    public void theAdminHasSold(int quantity) {
        saleId = ApiClient.post("/api/admin/sales",
                        Map.of("plantId", ctx.plantId, "quantity", quantity), ctx.adminToken())
                .then().statusCode(201).extract().path("data.id");
    }

    @When("the admin deletes that sale")
    public void theAdminDeletesThatSale() {
        ctx.lastResponse = ApiClient.delete("/api/admin/sales/" + saleId, ctx.adminToken());
    }

    @Then("the sale has total price {double} and customer {string}")
    public void theSaleHasTotalAndCustomer(double total, String customer) {
        assertEquals(total, ctx.lastResponse.jsonPath().getDouble("data.totalPrice"), 0.001,
                "totalPrice");
        assertEquals(customer, ctx.lastResponse.jsonPath().getString("data.customer"));
    }

    @Then("the purchase has unit price {double} and total price {double}")
    public void thePurchaseHasPrices(double unitPrice, double total) {
        assertEquals(unitPrice, ctx.lastResponse.jsonPath().getDouble("data.unitPrice"), 0.001,
                "unitPrice");
        assertEquals(total, ctx.lastResponse.jsonPath().getDouble("data.totalPrice"), 0.001,
                "totalPrice");
    }

    // ================================================================ UI: Admin App

    @Given("a second plant with price {int} and stock {int} exists")
    public void aSecondPlantExists(int price, int stock) {
        secondPlantName = Data.unique("Plant");
        secondPlantId = ApiClient.createPlant(ctx.adminToken(), secondPlantName, price, stock);
    }

    @When("the admin opens the Sell Plant page")
    public void theAdminOpensTheSellPlantPage() {
        new SellPlantPage(ctx.page).open();
    }

    @When("the admin selects the plant and enters the quantity {int}")
    public void theAdminSelectsThePlant(int quantity) {
        SellPlantPage sell = new SellPlantPage(ctx.page);
        sell.selectPlant(ctx.plantId);
        sell.enterQuantity(String.valueOf(quantity));
    }

    @When("the admin presses Sell")
    public void theAdminPressesSell() {
        new SellPlantPage(ctx.page).sell();
    }

    @Then("the sale summary shows {string}")
    public void theSaleSummaryShows(String text) {
        assertThat(new SellPlantPage(ctx.page).summary()).hasText(text);
    }

    @Then("the Sales page is shown")
    public void theSalesPageIsShown() {
        assertThat(ctx.page).hasURL(Pattern.compile(".*/admin/sales$"));
    }

    @Then("the Sell Plant list shows the second plant as {string}")
    public void theSellPlantListShowsTheSecondPlant(String stockText) {
        assertThat(new SellPlantPage(ctx.page).option(secondPlantId))
                .hasText(secondPlantName + " " + stockText);
    }

    @Then("the Sell Plant list does not show the plant")
    public void theSellPlantListDoesNotShowThePlant() {
        // The list is loaded at this point (the previous step waited for the second plant).
        assertThat(new SellPlantPage(ctx.page).option(ctx.plantId)).hasCount(0);
    }

    @When("the admin searches the Sales page for the plant")
    public void theAdminSearchesTheSalesPage() {
        ctx.page.navigate(Config.BASE_URL + "/admin/sales?search="
                + URLEncoder.encode(ctx.plantName, StandardCharsets.UTF_8));
    }

    @Then("the Sales list shows the plant with quantity {string}, total {string} and customer {string}")
    public void theSalesListShowsThePlant(String quantity, String total, String customer) {
        Locator row = ctx.page.locator("#sales-body tr",
                new Page.LocatorOptions().setHasText(ctx.plantName)).first();
        assertThat(row.locator(".sale-quantity")).hasText(quantity);
        assertThat(row.locator(".sale-total")).hasText(total);
        assertThat(row.locator(".sale-customer")).hasText(customer);
    }

    // ================================================================ UI: Client App

    @When("the client opens the Buy Plant page for the plant")
    public void theClientOpensTheBuyPlantPage() {
        new BuyPlantPage(ctx.page).open(ctx.plantId, ctx.plantName);
    }

    @When("the client enters the quantity {int}")
    public void theClientEntersTheQuantity(int quantity) {
        new BuyPlantPage(ctx.page).enterQuantity(String.valueOf(quantity));
    }

    @When("the client presses Confirm Purchase")
    public void theClientPressesConfirmPurchase() {
        new BuyPlantPage(ctx.page).confirm();
    }

    @Then("the Buy Plant total price is {string}")
    public void theBuyPlantTotalPriceIs(String total) {
        assertThat(new BuyPlantPage(ctx.page).totalPrice()).hasText(total);
    }

    @Then("the My Purchases page is shown")
    public void theMyPurchasesPageIsShown() {
        assertThat(ctx.page).hasURL(Pattern.compile(".*/client/purchases.*"));
    }

    @Then("the Buy Plant page shows {string}")
    public void theBuyPlantPageShows(String message) {
        Locator box = new BuyPlantPage(ctx.page).outOfStockMessage();
        assertThat(box).isVisible();
        assertThat(box).containsText(message);
    }

    @Then("the Confirm Purchase button is disabled")
    public void theConfirmPurchaseButtonIsDisabled() {
        assertThat(new BuyPlantPage(ctx.page).confirmButton()).isDisabled();
    }

    @Then("the Buy Plant page shows the available stock {string}")
    public void theBuyPlantPageShowsTheAvailableStock(String stock) {
        assertThat(new BuyPlantPage(ctx.page).availableStock()).hasText(stock);
    }
}
