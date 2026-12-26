package com.group.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.group.api.ApiClient;
import com.group.pages.AdminUsersPage;
import com.group.support.Data;
import com.group.support.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.Map;

/** Member 5: Registration API and User Management UI. */
public class M5UserSteps {
    private static final String PASSWORD = "Plant@123";
    private final TestContext ctx;

    public M5UserSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    // ------------------------------------------------------------ Registration API

    @Given("a registered client exists")
    public void aRegisteredClientExists() {
        ctx.username = Data.unique("au_");
        ctx.password = PASSWORD;
        ApiClient.register(ctx.username, ctx.username + "@example.com", PASSWORD, null)
                .then().statusCode(201);
    }

    @When("a guest registers a new client with a unique username")
    public void registerUnique() {
        ctx.username = Data.unique("au_");
        ctx.password = PASSWORD;
        ctx.lastResponse = ApiClient.register(
                ctx.username, ctx.username + "@example.com", PASSWORD, null);
    }

    @When("a guest registers a new client and also sends the field role with the value {string}")
    public void registerWithRole(String role) {
        ctx.username = Data.unique("au_");
        ctx.password = PASSWORD;
        ctx.lastResponse = ApiClient.register(ctx.username, ctx.username + "@example.com",
                PASSWORD, Map.of("role", role));
    }

    @When("a guest registers another client with the same username in upper case")
    public void registerSameUsernameUpper() {
        String other = Data.unique("ot_");
        ctx.lastResponse = ApiClient.register(
                ctx.username.toUpperCase(), other + "@example.com", PASSWORD, null);
    }

    @When("the registered client logs in through the client API")
    public void theRegisteredClientLogsIn() {
        ctx.lastResponse = ApiClient.login("client", ctx.username, ctx.password);
    }

    @Then("the new account has the role {string}")
    public void theNewAccountHasTheRole(String role) {
        assertEquals(role, ctx.lastResponse.jsonPath().getString("data.role"));
    }

    // ------------------------------------------------------------ User Management UI

    @When("the admin opens the Users page for that client")
    public void openUsersPage() {
        new AdminUsersPage(ctx.page).openFor(ctx.username);
    }

    @When("the admin presses Deactivate and then Confirm")
    public void deactivateAndConfirm() {
        AdminUsersPage users = new AdminUsersPage(ctx.page);
        users.clickDeactivate(ctx.username);
        users.confirmInDialog();
    }

    @When("the admin presses Deactivate and then Cancel")
    public void deactivateAndCancel() {
        AdminUsersPage users = new AdminUsersPage(ctx.page);
        users.clickDeactivate(ctx.username);
        users.cancelInDialog();
    }

    @Then("the client status is {string}")
    public void theClientStatusIs(String status) {
        // Playwright assertions retry until they pass, so this is safe for "will become X".
        assertThat(new AdminUsersPage(ctx.page).statusBadge(ctx.username)).hasText(status);
    }

    /**
     * Use this (not "the client status is") to prove that something did NOT change.
     * A retrying assertion passes at the first moment it is true, which can be too early:
     * the Cancel bug deactivates the user about 0.4 s AFTER the dialog closes.
     * So we watch the real status in the Admin API for a few seconds.
     */
    @Then("the client remains {string} for {int} seconds")
    public void theClientRemains(String status, int seconds) {
        String expected = status.toUpperCase();
        long end = System.currentTimeMillis() + seconds * 1000L;
        do {
            assertEquals(expected, adminApiStatus(), "client status in the Admin API");
            ctx.page.waitForTimeout(250);
        } while (System.currentTimeMillis() < end);
        assertThat(new AdminUsersPage(ctx.page).statusBadge(ctx.username)).hasText(status);
    }

    private String adminApiStatus() {
        return ApiClient.get("/api/admin/users?search=" + ctx.username, ctx.adminToken())
                .then().statusCode(200).extract().path("data.content[0].status");
    }
}
