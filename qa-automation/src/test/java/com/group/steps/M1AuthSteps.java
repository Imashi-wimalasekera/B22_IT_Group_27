package com.group.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.group.api.ApiClient;
import com.group.pages.AdminLoginPage;
import com.group.support.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.regex.Pattern;

/** Member 1: login and access control (API + UI). */
public class M1AuthSteps {
    private final TestContext ctx;

    public M1AuthSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    // ------------------------------------------------------------ API

    @When("a login request is sent to the {word} API with username {string} and password {string}")
    public void aLoginRequestIsSent(String app, String username, String password) {
        ctx.lastResponse = ApiClient.login(app, username, password);
    }

    @Then("the response contains a token")
    public void theResponseContainsAToken() {
        assertNotNull(ctx.lastResponse.jsonPath().getString("data.token"), "token in response");
    }

    // ------------------------------------------------------------ UI

    @Given("the admin login page is open")
    public void theAdminLoginPageIsOpen() {
        new AdminLoginPage(ctx.page).open();
    }

    @When("the user logs in with username {string} and password {string}")
    public void theUserLogsIn(String username, String password) {
        new AdminLoginPage(ctx.page).login(username, password);
    }

    @Then("the Dashboard page is shown")
    public void theDashboardPageIsShown() {
        assertThat(ctx.page).hasURL(Pattern.compile(".*/admin/dashboard"));
        assertThat(ctx.page.locator("body")).containsText("Client Users");
    }

    @Then("the login page shows the message {string}")
    public void theLoginPageShowsTheMessage(String message) {
        assertThat(new AdminLoginPage(ctx.page).message()).containsText(message);
    }

    @When("the admin logs out")
    public void theAdminLogsOut() {
        ctx.page.locator("button:has-text('Logout')").click();
    }
}
