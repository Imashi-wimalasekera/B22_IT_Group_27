package com.group.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.group.api.ApiClient;
import com.group.support.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Member 4: Sales and Buy Plant API. */
public class M4SalesSteps {
    private final TestContext ctx;
    private int saleId;

    public M4SalesSteps(TestContext ctx) {
        this.ctx = ctx;
    }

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

    private static final ZoneId SRI_LANKA = ZoneId.of("Asia/Colombo");
    private static final int MISSING_PLANT_ID = 999999;

    @When("the client buys {int} of a plant that does not exist")
    public void theClientBuysAPlantThatDoesNotExist(int quantity) {
        ctx.lastResponse = ApiClient.post("/api/client/purchases",
                Map.of("plantId", MISSING_PLANT_ID, "quantity", quantity), ctx.clientToken());
    }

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
}
