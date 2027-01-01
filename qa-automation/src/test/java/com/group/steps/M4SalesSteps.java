package com.group.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.group.api.ApiClient;
import com.group.config.Config;
import com.group.pages.AdminSalesPage;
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
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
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

    // ================================================================ more API rules (Task 1 cases)

    /** Sri Lanka calendar day, used by the Sales date filter (SRS v2.2). */
    private static final ZoneId SRI_LANKA = ZoneId.of("Asia/Colombo");

    /** An id far above anything the tests create. */
    private static final int MISSING_PLANT_ID = 999999;

    @When("the client buys {int} of a plant that does not exist")
    public void theClientBuysAPlantThatDoesNotExist(int quantity) {
        ctx.lastResponse = ApiClient.post("/api/client/purchases",
                Map.of("plantId", MISSING_PLANT_ID, "quantity", quantity), ctx.clientToken());
    }

    /** Sends the quantity exactly as written: "1.5" as a decimal number, anything else as text. */
    @When("the client sends a purchase with the quantity value {string}")
    public void theClientSendsAPurchaseWithTheQuantityValue(String value) {
        Map<String, Object> body = new HashMap<>();
        body.put("plantId", ctx.plantId);
        body.put("quantity", value.matches("-?\\d+\\.\\d+") ? (Object) Double.valueOf(value) : value);
        ctx.lastResponse = ApiClient.post("/api/client/purchases", body, ctx.clientToken());
    }

    @When("the client sends a purchase without a quantity")
    public void theClientSendsAPurchaseWithoutAQuantity() {
        ctx.lastResponse = ApiClient.post("/api/client/purchases",
                Map.of("plantId", ctx.plantId), ctx.clientToken());
    }

    @When("the admin token is used to buy {int} of the plant")
    public void theAdminTokenIsUsedToBuy(int quantity) {
        ctx.lastResponse = ApiClient.post("/api/client/purchases",
                Map.of("plantId", ctx.plantId, "quantity", quantity), ctx.adminToken());
    }

    @When("the client requests the purchase details of the plant")
    public void theClientRequestsThePurchaseDetails() {
        ctx.lastResponse = ApiClient.get("/api/client/plants/" + ctx.plantId + "/buy-info",
                ctx.clientToken());
    }

    @Then("the purchase details show available stock {int} and out of stock {word}")
    public void thePurchaseDetailsShow(int stock, String outOfStock) {
        assertEquals(ctx.plantName, ctx.lastResponse.jsonPath().getString("data.plantName"));
        assertEquals(stock, ctx.lastResponse.jsonPath().getInt("data.availableStock"),
                "availableStock");
        assertEquals(Boolean.parseBoolean(outOfStock),
                ctx.lastResponse.jsonPath().getBoolean("data.outOfStock"), "outOfStock");
    }

    @Given("the client has bought {int} of the plant")
    public void theClientHasBought(int quantity) {
        ApiClient.post("/api/client/purchases",
                        Map.of("plantId", ctx.plantId, "quantity", quantity), ctx.clientToken())
                .then().statusCode(201);
    }

    @Given("the admin has changed the plant price to {int}")
    public void theAdminHasChangedThePlantPrice(int price) {
        var plant = ApiClient.get("/api/admin/plants/" + ctx.plantId, ctx.adminToken())
                .then().statusCode(200).extract().jsonPath();
        ApiClient.put("/api/admin/plants/" + ctx.plantId,
                        Map.of("name", ctx.plantName,
                                "categoryId", plant.getInt("data.categoryId"),
                                "price", price,
                                "quantity", plant.getInt("data.quantity")),
                        ctx.adminToken())
                .then().statusCode(200);
    }

    @When("the admin lists the sales for the plant")
    public void theAdminListsTheSalesForThePlant() {
        listSales("search=" + encode(ctx.plantName));
    }

    @When("the admin lists the sales for the plant name in upper case")
    public void theAdminListsTheSalesInUpperCase() {
        listSales("search=" + encode(ctx.plantName.toUpperCase()));
    }

    @When("the admin lists the sales for the plant with customer type {string}")
    public void theAdminListsTheSalesWithCustomerType(String type) {
        listSales("search=" + encode(ctx.plantName) + "&customerType=" + type);
    }

    /** day = "today" or "yesterday", as a Sri Lanka calendar day. */
    @When("the admin lists the sales for the plant sold {word}")
    public void theAdminListsTheSalesSoldOn(String day) {
        LocalDate date = LocalDate.now(SRI_LANKA);
        if ("yesterday".equals(day)) {
            date = date.minusDays(1);
        }
        listSales("search=" + encode(ctx.plantName) + "&soldFrom=" + date + "&soldTo=" + date);
    }

    @When("the admin lists the sales sold from {string} to {string}")
    public void theAdminListsTheSalesSoldFromTo(String from, String to) {
        listSales("soldFrom=" + from + "&soldTo=" + to);
    }

    @Then("the sales list has {int} record(s)")
    public void theSalesListHasRecords(int count) {
        assertEquals(count, ctx.lastResponse.jsonPath().getInt("data.totalElements"),
                "totalElements. Body: " + ctx.lastResponse.asString());
    }

    @Then("every sale in the list has customer {string} and customer type {string}")
    public void everySaleHasCustomer(String customer, String type) {
        List<String> customers = ctx.lastResponse.jsonPath().getList("data.content.customer");
        List<String> types = ctx.lastResponse.jsonPath().getList("data.content.customerType");
        assertTrue(!customers.isEmpty(), "the list is empty");
        customers.forEach(c -> assertEquals(customer, c, "customer"));
        types.forEach(t -> assertEquals(type, t, "customerType"));
    }

    @Then("the sale in the list has customer {string}, unit price {double} and total price {double}")
    public void theSaleInTheListHas(String customer, double unitPrice, double total) {
        var json = ctx.lastResponse.jsonPath();
        assertEquals(1, json.getInt("data.totalElements"), "totalElements");
        assertEquals(customer, json.getString("data.content[0].customer"));
        assertEquals(unitPrice, json.getDouble("data.content[0].unitPrice"), 0.001, "unitPrice");
        assertEquals(total, json.getDouble("data.content[0].totalPrice"), 0.001, "totalPrice");
    }

    @Then("every sold date in the list is a UTC time")
    public void everySoldDateIsUtc() {
        List<String> dates = ctx.lastResponse.jsonPath().getList("data.content.soldDate");
        assertTrue(!dates.isEmpty(), "the list is empty");
        dates.forEach(d -> assertTrue(d.endsWith("Z"), "soldDate should end with Z: " + d));
    }

    private void listSales(String query) {
        ctx.lastResponse = ApiClient.get("/api/admin/sales?" + query, ctx.adminToken());
    }

    private static String encode(String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8);
    }

    // ================================================================ more UI: Sales page (Task 1 cases)

    @When("the admin opens the Sales page")
    public void theAdminOpensTheSalesPage() {
        new AdminSalesPage(ctx.page).open();
    }

    @Then("the Sales table has the columns {string}")
    public void theSalesTableHasTheColumns(String columns) {
        String[] expected = Arrays.stream(columns.split(",")).map(String::trim)
                .toArray(String[]::new);
        assertThat(new AdminSalesPage(ctx.page).headers()).hasText(expected);
    }

    @Then("the Sales list is sorted by Sold date, newest first")
    public void theSalesListIsSortedBySoldDateNewestFirst() {
        assertThat(new AdminSalesPage(ctx.page).soldDateHeader())
                .hasAttribute("aria-sort", "descending");
    }

    @When("the admin searches the Sales page for the plant name in lower case")
    public void theAdminSearchesForThePlantNameInLowerCase() {
        searchSalesPage(ctx.plantName.toLowerCase());
    }

    @When("the admin searches the Sales page for {string}")
    public void theAdminSearchesTheSalesPageFor(String text) {
        searchSalesPage(text);
    }

    @When("the admin filters the Sales page by customer type {string} for the plant")
    public void theAdminFiltersByCustomerType(String type) {
        AdminSalesPage sales = new AdminSalesPage(ctx.page);
        sales.open();
        sales.typeSearch(ctx.plantName);
        sales.selectCustomerType(type);
        sales.pressSearch();
        assertThat(ctx.page).hasURL(Pattern.compile(".*customerType=" + type.toUpperCase() + ".*"));
    }

    @When("the admin filters the Sales page from {string} to {string}")
    public void theAdminFiltersTheSalesPageByDate(String from, String to) {
        AdminSalesPage sales = new AdminSalesPage(ctx.page);
        sales.open();
        sales.setSoldFrom(from);
        sales.setSoldTo(to);
        sales.pressSearch();
    }

    @Then("the Sales list has {int} row(s) for the plant")
    public void theSalesListHasRowsForThePlant(int count) {
        assertThat(new AdminSalesPage(ctx.page).rowsWithText(ctx.plantName)).hasCount(count);
    }

    @Then("every row in the Sales list has customer {string}")
    public void everyRowHasCustomer(String customer) {
        AdminSalesPage sales = new AdminSalesPage(ctx.page);
        // Waits until the search result replaced every other customer, then checks there is a row.
        assertThat(sales.customerCells()
                .filter(new Locator.FilterOptions().setHasNotText(customer))).hasCount(0);
        assertThat(sales.customerCells().first()).hasText(customer);
    }

    @Then("the Sales page shows the message {string}")
    public void theSalesPageShowsTheMessage(String message) {
        AdminSalesPage sales = new AdminSalesPage(ctx.page);
        assertThat(sales.rows()).hasCount(1);
        assertThat(sales.rows().first()).hasText(message);
    }

    @Then("the Sold to field shows the message {string}")
    public void theSoldToFieldShowsTheMessage(String message) {
        AdminSalesPage sales = new AdminSalesPage(ctx.page);
        assertThat(sales.soldToError()).isVisible();
        assertThat(sales.soldToError()).hasText(message);
    }

    @When("the admin presses Delete on the {string} sale of the plant")
    public void theAdminPressesDeleteOnTheSale(String customer) {
        ctx.page.navigate(Config.BASE_URL + "/admin/sales?search=" + encode(ctx.plantName));
        Locator row = ctx.page.locator("#sales-body tr", new Page.LocatorOptions()
                .setHasText(ctx.plantName)).filter(new Locator.FilterOptions().setHasText(customer))
                .first();
        row.locator(".btn-delete").click();
    }

    @Then("the delete dialog says {string}")
    public void theDeleteDialogSays(String text) {
        Locator dialog = new AdminSalesPage(ctx.page).deleteDialog();
        assertThat(dialog).isVisible();
        assertThat(dialog).containsText(text);
    }

    @When("the admin confirms the deletion")
    public void theAdminConfirmsTheDeletion() {
        new AdminSalesPage(ctx.page).deleteDialog()
                .getByRole(com.microsoft.playwright.options.AriaRole.BUTTON,
                        new Locator.GetByRoleOptions().setName("Delete").setExact(true))
                .click();
    }

    private void searchSalesPage(String text) {
        AdminSalesPage sales = new AdminSalesPage(ctx.page);
        sales.open();
        sales.typeSearch(text);
        sales.pressSearch();
        assertThat(ctx.page).hasURL(Pattern.compile(".*search=.*"));
    }

    // ================================================================ more UI: Buy Plant page (Task 1 cases)

    @When("a guest opens the Buy Plant page for the plant")
    public void aGuestOpensTheBuyPlantPage() {
        ctx.page.navigate(Config.BASE_URL + "/client/plants/" + ctx.plantId + "/buy");
    }

    @Then("the client login page is shown with a return to the Buy Plant page")
    public void theClientLoginPageIsShownWithAReturn() {
        assertThat(ctx.page).hasURL(Pattern.compile(
                ".*/client/login\\?returnTo=%2Fclient%2Fplants%2F" + ctx.plantId + "%2Fbuy$"));
    }

    @When("the guest logs in with the default client account")
    public void theGuestLogsInWithTheDefaultClientAccount() {
        new com.group.pages.ClientLoginPage(ctx.page).login(Config.CLIENT_USER, Config.CLIENT_PASS);
    }

    @Then("the Buy Plant page for the plant is shown")
    public void theBuyPlantPageForThePlantIsShown() {
        assertThat(ctx.page).hasURL(Pattern.compile(".*/client/plants/" + ctx.plantId + "/buy$"));
        assertThat(new BuyPlantPage(ctx.page).plantName()).hasText(ctx.plantName);
    }

    @Then("the Buy Plant page shows unit price {string}, available stock {string}, quantity {string} and total {string}")
    public void theBuyPlantPageShowsTheDetails(String unitPrice, String stock, String quantity,
                                               String total) {
        BuyPlantPage buy = new BuyPlantPage(ctx.page);
        assertThat(buy.plantName()).hasText(ctx.plantName);
        assertThat(buy.unitPrice()).hasText(unitPrice);
        assertThat(buy.availableStock()).hasText(stock);
        assertThat(buy.quantity()).hasValue(quantity);
        assertThat(buy.totalPrice()).hasText(total);
    }

    /** For values that are not whole numbers, such as "1.5" or an empty field. */
    @When("the client enters the quantity {string}")
    public void theClientEntersTheQuantityText(String quantity) {
        new BuyPlantPage(ctx.page).enterQuantity(quantity);
    }

    @When("the client presses Cancel on the Buy Plant page")
    public void theClientPressesCancel() {
        new BuyPlantPage(ctx.page).cancel();
    }

    @Then("the Plant Details page for the plant is shown")
    public void thePlantDetailsPageIsShown() {
        assertThat(ctx.page).hasURL(Pattern.compile(".*/client/plants/" + ctx.plantId + "$"));
    }

    @Then("the plant has no sales")
    public void thePlantHasNoSales() {
        int total = ApiClient.get("/api/admin/sales?search=" + encode(ctx.plantName), ctx.adminToken())
                .then().statusCode(200).extract().path("data.totalElements");
        assertEquals(0, total, "sales of the plant");
    }

    @When("the client opens the Buy Plant page for a plant that does not exist")
    public void theClientOpensTheBuyPlantPageForAMissingPlant() {
        ctx.page.navigate(Config.BASE_URL + "/client/plants/" + MISSING_PLANT_ID + "/buy");
    }

    @Then("the Buy Plant page shows the not found message {string}")
    public void theBuyPlantPageShowsTheNotFoundMessage(String message) {
        Locator card = new BuyPlantPage(ctx.page).notFoundCard();
        assertThat(card).isVisible();
        assertThat(card.locator("[data-testid=not-found-message]")).hasText(message);
    }
}
