package com.group.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.group.api.ApiClient;
import com.group.config.Config;
import com.group.pages.AdminLoginPage;
import com.group.pages.ClientLoginPage;
import com.group.support.Data;
import com.group.support.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import java.util.regex.Pattern;

/**
 * Steps used by several members. A sentence may be defined ONLY ONCE in the whole project,
 * otherwise Cucumber fails with "Ambiguous step". Put shared sentences here.
 */
public class CommonSteps {
    private final TestContext ctx;

    public CommonSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    // ------------------------------------------------------------ UI login helpers

    @Given("the admin is logged in")
    public void theAdminIsLoggedIn() {
        AdminLoginPage login = new AdminLoginPage(ctx.page);
        login.open();
        login.login(Config.ADMIN_USER, Config.ADMIN_PASS);
        assertThat(ctx.page).hasURL(Pattern.compile(".*/admin/dashboard"));
    }

    @Given("the client is logged in")
    public void theClientIsLoggedIn() {
        ClientLoginPage login = new ClientLoginPage(ctx.page);
        login.open();
        login.login(Config.CLIENT_USER, Config.CLIENT_PASS);
        assertThat(ctx.page).hasURL(Pattern.compile(".*/client/plants.*"));
    }

    // ------------------------------------------------------------ shared test data

    @Given("a plant with price {int} and stock {int} exists")
    public void aPlantExists(int price, int stock) {
        ctx.plantName = Data.unique("Plant");
        ctx.plantId = ApiClient.createPlant(ctx.adminToken(), ctx.plantName, price, stock);
    }

    @Then("the plant stock is {int}")
    public void thePlantStockIs(int expected) {
        assertEquals(expected, ApiClient.plantStock(ctx.adminToken(), ctx.plantId),
                "stock of the plant in the Admin API");
    }

    // ------------------------------------------------------------ API response checks

    @Then("the response status is {int}")
    public void theResponseStatusIs(int status) {
        assertEquals(status, ctx.lastResponse.statusCode(),
                "HTTP status. Body: " + ctx.lastResponse.asString());
    }

    @Then("the response message is {string}")
    public void theResponseMessageIs(String message) {
        assertEquals(message, ctx.lastResponse.jsonPath().getString("message"));
    }

    @Then("the response error for {string} is {string}")
    public void theResponseErrorForIs(String field, String message) {
        assertEquals(message, ctx.lastResponse.jsonPath().getString("errors." + field));
    }

    // ------------------------------------------------------------ UI message checks

    @Then("the page shows the success message {string}")
    public void thePageShowsTheSuccessMessage(String message) {
        assertThat(ctx.page.locator(".alert:visible").first()).containsText(message);
    }

    @Then("a validation message {string} is shown")
    public void aValidationMessageIsShown(String message) {
        assertThat(ctx.page.locator(".invalid-feedback:visible").first()).containsText(message);
    }
}
