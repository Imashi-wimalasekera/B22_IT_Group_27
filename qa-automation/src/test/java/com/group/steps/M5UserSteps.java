package com.group.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.group.api.ApiClient;
import com.group.config.Config;
import com.group.pages.AdminUsersPage;
import com.group.pages.ClientLoginPage;
import com.group.support.Data;
import com.group.support.TestContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Member 5: Registration API and User Management UI. */
public class M5UserSteps {
    private static final String PASSWORD = "Member5@123";
    private final TestContext ctx;

    public M5UserSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    // ------------------------------------------------------------ Registration UI

    @Given("the guest is on the client registration page")
    public void guestOpensRegistrationPage() {
        ctx.page.navigate(Config.BASE_URL + "/client/register");
    }

    @When("the guest registers a new client with a unique username through the UI")
    public void guestRegistersUniqueClientThroughUi() {
        createUniqueClient();
        submitRegistration(ctx.username, ctx.username + "@example.com", PASSWORD, PASSWORD);
    }

    @When("the guest submits registration with username {string}, email {string}, password {string}, and confirmation {string}")
    public void guestSubmitsRegistration(String username, String email, String password,
                                         String confirmation) {
        ctx.username = username;
        submitRegistration(username, email, password, confirmation);
    }

    @When("the guest submits registration with username {string} and email {string}, and blank passwords")
    public void guestSubmitsRegistrationWithBlankPasswords(String username, String email) {
        ctx.username = username;
        submitRegistration(username, email, "", "");
    }

    @Then("registration succeeds and leaves the guest logged out")
    public void registrationSucceedsAndLeavesGuestLoggedOut() {
        assertThat(ctx.page).hasURL(Pattern.compile(".*/client/login.*"));
        assertThat(new ClientLoginPage(ctx.page).message())
                .containsText("Registration successful. Please log in.");
        assertThat(ctx.page.locator("#username")).isVisible();
        assertThat(ctx.page.locator("#password")).isVisible();
    }

    @Then("registration is rejected with validation message {string}")
    public void registrationIsRejectedWithValidationMessage(String message) {
        assertThat(ctx.page).hasURL(Pattern.compile(".*/client/register.*"));
        assertThat(ctx.page.locator(".invalid-feedback:visible").first()).containsText(message);
    }

    @Then("the confirmation password is also required")
    public void confirmationPasswordIsAlsoRequired() {
        assertThat(ctx.page.locator("body")).containsText("Please confirm your password");
    }

    @Then("the rejected registration has not created an additional account")
    public void rejectedRegistrationHasNotCreatedAnAdditionalAccount() {
        Response response = usersBySearch(ctx.username);
        response.then().statusCode(200);
        List<String> usernames = response.jsonPath().getList("data.content.username");
        long expectedCount = "user".equalsIgnoreCase(ctx.username) ? 1 : 0;
        long actualCount = usernames.stream()
                .filter(name -> ctx.username.equalsIgnoreCase(name)).count();
        assertEquals(expectedCount, actualCount,
                "number of accounts matching username " + ctx.username);
    }

    // ------------------------------------------------------------ Registration API

    @Given("a registered client exists")
    public void aRegisteredClientExists() {
        createUniqueClient();
        ctx.lastResponse = ApiClient.register(ctx.username, ctx.username + "@example.com",
                PASSWORD, null);
        ctx.lastResponse.then().statusCode(201);
    }

    @Given("an inactive registered client exists")
    public void anInactiveRegisteredClientExists() {
        aRegisteredClientExists();
        ctx.userId = findUserId(ctx.username);
        ctx.lastResponse = ApiClient.patch(
                "/api/admin/users/" + ctx.userId + "/deactivate", ctx.adminToken());
        ctx.lastResponse.then().statusCode(200);
    }

    @Given("one active and one inactive registered client exist")
    public void activeAndInactiveClientsExist() {
        aRegisteredClientExists();
        String activeUsername = ctx.username;
        createUniqueClient();
        ctx.lastResponse = ApiClient.register(ctx.username, ctx.username + "@example.com",
                PASSWORD, null);
        ctx.lastResponse.then().statusCode(201);
        ctx.otherUsername = activeUsername;
        ctx.userId = findUserId(ctx.username);
        ctx.lastResponse = ApiClient.patch(
                "/api/admin/users/" + ctx.userId + "/deactivate", ctx.adminToken());
        ctx.lastResponse.then().statusCode(200);
        assertEquals("ACTIVE", adminApiStatus(activeUsername),
                "active test client should remain active during setup");
        assertEquals("INACTIVE", adminApiStatus(ctx.username),
                "filtered test client should be inactive during setup");
    }

    @When("a guest registers a new client with a unique username")
    public void registerUnique() {
        createUniqueClient();
        ctx.lastResponse = ApiClient.register(
                ctx.username, ctx.username + "@example.com", PASSWORD, null);
    }

    @When("a guest registers a new client and also sends the field role with the value {string}")
    public void registerWithRole(String role) {
        createUniqueClient();
        ctx.lastResponse = ApiClient.register(ctx.username, ctx.username + "@example.com",
                PASSWORD, Map.of("role", role));
    }

    @When("a guest registers another client with the same username in upper case")
    public void registerSameUsernameUpper() {
        ctx.lastResponse = ApiClient.register(
                ctx.username.toUpperCase(), Data.unique("m5e_") + "@example.com", PASSWORD, null);
    }

    @When("the registered client logs in through the client API")
    public void registeredClientLogsInThroughClientApi() {
        ctx.lastResponse = ApiClient.login("client", ctx.username, ctx.password);
    }

    @When("a guest sends an empty registration object")
    public void sendEmptyRegistration() {
        ctx.lastResponse = ApiClient.post(
                "/api/client/public/auth/register", Map.of(), null);
    }

    @When("a guest registers with a username longer than 20 characters")
    public void registerWithLongUsername() {
        ctx.username = "m5_user_name_21_chars";
        ctx.lastResponse = ApiClient.post("/api/client/public/auth/register",
                registration("Long Name", "m5long@example.com", ctx.username, PASSWORD, PASSWORD),
                null);
    }

    @When("a guest registers with a password that has no uppercase letter")
    public void registerWithNoUppercasePassword() {
        ctx.username = Data.unique("m5l_");
        ctx.lastResponse = ApiClient.post("/api/client/public/auth/register",
                registration("No Uppercase", "m5lower@example.com", ctx.username,
                        "plant1234", "plant1234"), null);
    }

    @When("a guest registers with a short username containing a hyphen")
    public void registerWithShortHyphenatedUsername() {
        ctx.username = "ab-";
        ctx.lastResponse = ApiClient.post("/api/client/public/auth/register",
                registration("Short Name", "m5short@example.com", ctx.username,
                        PASSWORD, PASSWORD),
                null);
    }

    @When("a guest registers using the admin email in upper case")
    public void registerUsingAdminEmailUpperCase() {
        ctx.username = Data.unique("m5e_");
        ctx.lastResponse = ApiClient.post("/api/client/public/auth/register",
                registration("Duplicate Email", "ADMIN@QATRAINING.LOCAL",
                        ctx.username, PASSWORD, PASSWORD), null);
    }

    @When("a guest registers with an existing username and invalid email")
    public void registerExistingUsernameInvalidEmail() {
        ctx.username = "user";
        ctx.lastResponse = ApiClient.post("/api/client/public/auth/register",
                registration("Invalid Email", "not-an-email", ctx.username, PASSWORD, PASSWORD),
                null);
    }

    @When("an admin login is attempted with the registered client's credentials")
    public void adminLoginWithRegisteredClientCredentials() {
        ctx.lastResponse = ApiClient.login("admin", ctx.username, ctx.password);
    }

    @When("an admin requests the users list without paging or sorting parameters")
    public void adminRequestsDefaultUserList() {
        ctx.lastResponse = ApiClient.get("/api/admin/users", ctx.adminToken());
    }

    @When("an admin deactivates the registered client through the API")
    public void adminDeactivatesRegisteredClient() {
        ctx.userId = findUserId(ctx.username);
        ctx.lastResponse = ApiClient.patch(
                "/api/admin/users/" + ctx.userId + "/deactivate", ctx.adminToken());
    }

    @When("the admin deactivates the client again through the API")
    public void adminDeactivatesClientAgain() {
        ctx.lastResponse = ApiClient.patch(
                "/api/admin/users/" + findUserId(ctx.username) + "/deactivate",
                ctx.adminToken());
    }

    @When("the admin activates the already active client through the API")
    public void adminActivatesAlreadyActiveClient() {
        ctx.lastResponse = ApiClient.patch(
                "/api/admin/users/" + findUserId(ctx.username) + "/activate",
                ctx.adminToken());
    }

    @When("the client uses its token issued before deactivation")
    public void clientUsesTokenIssuedBeforeDeactivation() {
        ctx.lastResponse = ApiClient.get("/api/client/me", ctx.clientTokenBefore);
    }

    @When("the client logs in again and requests its profile")
    public void clientLogsInAgainAndRequestsProfile() {
        Response login = ApiClient.login("client", ctx.username, ctx.password);
        login.then().statusCode(200);
        assertEquals("Login successful", login.jsonPath().getString("message"));
        String newToken = login.jsonPath().getString("data.token");
        assertNotNull(newToken);
        ctx.lastResponse = ApiClient.get("/api/client/me", newToken);
    }

    @When("an admin attempts to deactivate the admin account")
    public void adminAttemptsToDeactivateAdminAccount() {
        Response login = ApiClient.login("admin", Config.ADMIN_USER, Config.ADMIN_PASS);
        login.then().statusCode(200);
        ctx.adminId = login.jsonPath().getInt("data.user.id");
        String token = login.jsonPath().getString("data.token");
        ctx.lastResponse = ApiClient.patch(
                "/api/admin/users/" + ctx.adminId + "/deactivate", token);
    }

    @When("the admin logs in again")
    public void adminLogsInAgain() {
        ctx.lastResponse = ApiClient.login("admin", Config.ADMIN_USER, Config.ADMIN_PASS);
    }

    @Then("the new account has the role {string}")
    public void theNewAccountHasTheRole(String role) {
        assertEquals(role, ctx.lastResponse.jsonPath().getString("data.role"));
    }

    @Then("the registration account status is {string}")
    public void registrationAccountStatusIs(String status) {
        assertEquals(status, ctx.lastResponse.jsonPath().getString("data.status"));
    }

    @Then("the response data status is {string}")
    public void responseDataStatusIs(String status) {
        assertEquals(status, ctx.lastResponse.jsonPath().getString("data.status"));
    }

    @Then("the registration response contains no token or password")
    public void registrationResponseContainsNoCredentials() {
        assertNull(ctx.lastResponse.jsonPath().get("data.token"));
        assertNull(ctx.lastResponse.jsonPath().get("data.password"));
        assertFalse(ctx.lastResponse.asString().contains(PASSWORD));
    }

    @Then("the registration errors contain all five required-field messages")
    public void requiredRegistrationErrorsArePresent() {
        assertEquals("Validation failed", ctx.lastResponse.jsonPath().getString("message"));
        assertEquals("Full name is required", ctx.lastResponse.jsonPath().getString("errors.fullName"));
        assertEquals("Email is required", ctx.lastResponse.jsonPath().getString("errors.email"));
        assertEquals("Username is required", ctx.lastResponse.jsonPath().getString("errors.username"));
        assertEquals("Password is required", ctx.lastResponse.jsonPath().getString("errors.password"));
        assertEquals("Please confirm your password",
                ctx.lastResponse.jsonPath().getString("errors.confirmPassword"));
    }

    @Then("the username validation contains only the length message")
    public void usernameValidationContainsOnlyLengthMessage() {
        assertEquals(Map.of("username", "Username must be between 4 and 20 characters"),
                ctx.lastResponse.jsonPath().getMap("errors"));
    }

    @Then("the response has no username validation error")
    public void responseHasNoUsernameValidationError() {
        assertNull(ctx.lastResponse.jsonPath().get("errors.username"));
    }

    @Then("the invalid API registration has not created an account")
    public void invalidApiRegistrationHasNotCreatedAnAccount() {
        assertEquals(0, exactUserCount(ctx.username));
    }

    @Then("the duplicate username still has exactly one account")
    public void duplicateUsernameStillHasExactlyOneAccount() {
        assertEquals(1, exactUserCount(ctx.username));
    }

    @Then("the default user list contains at most ten client records in newest-first UTC order")
    public void defaultUserListIsCorrectlySorted() {
        List<String> usernames = ctx.lastResponse.jsonPath().getList("data.content.username");
        List<String> names = ctx.lastResponse.jsonPath().getList("data.content.fullName");
        List<String> emails = ctx.lastResponse.jsonPath().getList("data.content.email");
        List<String> statuses = ctx.lastResponse.jsonPath().getList("data.content.status");
        List<String> registeredAt = ctx.lastResponse.jsonPath()
                .getList("data.content.registeredAt");
        assertTrue(usernames.size() <= 10);
        assertEquals(usernames.size(), names.size());
        assertEquals(usernames.size(), emails.size());
        assertEquals(usernames.size(), statuses.size());
        assertEquals(usernames.size(), registeredAt.size());
        assertFalse(usernames.contains(Config.ADMIN_USER));
        for (int i = 0; i < registeredAt.size(); i++) {
            assertNotNull(usernames.get(i));
            assertNotNull(names.get(i));
            assertNotNull(emails.get(i));
            assertNotNull(statuses.get(i));
            assertTrue(registeredAt.get(i).endsWith("Z"),
                    "registeredAt should be UTC: " + registeredAt.get(i));
            Instant.parse(registeredAt.get(i));
            if (i > 0) {
                assertTrue(!Instant.parse(registeredAt.get(i - 1))
                                .isBefore(Instant.parse(registeredAt.get(i))),
                        "users should be ordered newest first");
            }
        }
    }

    @Then("the registered client appears as {string} in the user list")
    public void registeredClientAppearsWithStatusInList(String status) {
        Response response = usersBySearchAndStatus(ctx.username, status.toUpperCase());
        response.then().statusCode(200);
        assertEquals(ctx.username, response.jsonPath().getString("data.content[0].username"));
        assertEquals(status.toUpperCase(), response.jsonPath().getString("data.content[0].status"));
    }

    @Then("the old token is rejected with the inactive-account message")
    public void oldTokenRejectedForInactiveAccount() {
        assertEquals(401, ctx.lastResponse.statusCode());
        assertEquals("Your account is inactive. Please contact support.",
                ctx.lastResponse.jsonPath().getString("message"));
    }

    @Then("the old token is rejected as invalid after reactivation")
    public void oldTokenRejectedAfterReactivation() {
        assertEquals(401, ctx.lastResponse.statusCode());
        assertEquals("Invalid or expired token",
                ctx.lastResponse.jsonPath().getString("message"));
    }

    // ------------------------------------------------------------ User Management UI

    @When("the admin opens the Users page for that client")
    public void openUsersPage() {
        new AdminUsersPage(ctx.page).openFor(ctx.username);
    }

    @When("the admin searches for that client by username")
    public void adminSearchesForClientByUsername() {
        new AdminUsersPage(ctx.page).searchFor(ctx.username);
    }

    @When("the admin opens the full Users page")
    public void adminOpensFullUsersPage() {
        ctx.page.navigate(Config.BASE_URL + "/admin/users");
    }

    @When("the admin opens the deactivation dialog")
    public void adminOpensDeactivationDialog() {
        new AdminUsersPage(ctx.page).clickDeactivate(ctx.username);
    }

    @When("the admin confirms deactivation")
    public void adminConfirmsDeactivation() {
        new AdminUsersPage(ctx.page).confirmInDialog();
    }

    @When("the admin presses Deactivate and then Cancel")
    public void deactivateAndCancel() {
        AdminUsersPage users = new AdminUsersPage(ctx.page);
        users.clickDeactivate(ctx.username);
        users.cancelInDialog();
    }

    @When("the admin activates that client")
    public void adminActivatesClientInUi() {
        new AdminUsersPage(ctx.page).clickActivate(ctx.username);
    }

    @Then("the activated client has no confirmation dialog")
    public void activatedClientHasNoConfirmationDialog() {
        assertEquals(0, ctx.page.locator(".modal.show").count());
    }

    @When("the admin selects Inactive in the status filter")
    public void adminSelectsInactiveFilter() {
        Locator filter = ctx.page.locator("select");
        assertEquals("All", filter.locator("option:checked").innerText());
        new AdminUsersPage(ctx.page).showInactiveOnly();
    }

    @When("the client navigates directly to the admin Users page")
    public void clientNavigatesToAdminUsers() {
        ctx.page.navigate(Config.BASE_URL + "/admin/users");
    }

    @When("the client navigates directly to the registration page")
    public void clientNavigatesToRegistrationPage() {
        ctx.page.navigate(Config.BASE_URL + "/client/register");
    }

    @Given("a client registered through the registration page is logged in")
    public void uiRegisteredClientIsLoggedIn() {
        createUniqueClient();
        guestOpensRegistrationPage();
        submitRegistration(ctx.username, ctx.username + "@example.com", PASSWORD, PASSWORD);
        assertThat(ctx.page).hasURL(Pattern.compile(".*/client/login.*"));
        new ClientLoginPage(ctx.page).login(ctx.username, PASSWORD);
        assertThat(ctx.page).hasURL(Pattern.compile(".*/client/plants.*"));
    }

    @Given("a client registered through the registration page has an API token")
    public void uiRegisteredClientHasApiToken() {
        createUniqueClient();
        guestOpensRegistrationPage();
        submitRegistration(ctx.username, ctx.username + "@example.com", PASSWORD, PASSWORD);
        assertThat(ctx.page).hasURL(Pattern.compile(".*/client/login.*"));
        assertThat(new ClientLoginPage(ctx.page).message())
                .containsText("Registration successful. Please log in.");
        Response login = ApiClient.login("client", ctx.username, PASSWORD);
        login.then().statusCode(200);
        ctx.clientTokenBefore = login.jsonPath().getString("data.token");
        ctx.userId = findUserId(ctx.username);
        ApiClient.get("/api/client/me", ctx.clientTokenBefore).then().statusCode(200);
    }

    @When("the admin deactivates this client through the API")
    public void adminDeactivatesThisClient() {
        ctx.userId = findUserId(ctx.username);
        ctx.lastResponse = ApiClient.patch(
                "/api/admin/users/" + ctx.userId + "/deactivate", ctx.adminToken());
        ctx.lastResponse.then().statusCode(200);
    }

    @When("the admin reactivates this client through the API")
    public void adminReactivatesThisClient() {
        ctx.lastResponse = ApiClient.patch(
                "/api/admin/users/" + ctx.userId + "/activate", ctx.adminToken());
        ctx.lastResponse.then().statusCode(200);
    }

    @When("the client reloads the current page")
    public void clientReloadsCurrentPage() {
        ctx.page.reload();
    }

    @Then("the client status is {string}")
    public void theClientStatusIs(String status) {
        assertThat(new AdminUsersPage(ctx.page).statusBadge(ctx.username)).hasText(status);
    }

    @Then("the client row is shown with Active status")
    public void clientRowIsShownWithActiveStatus() {
        assertThat(new AdminUsersPage(ctx.page).row(ctx.username)).isVisible();
        assertThat(new AdminUsersPage(ctx.page).statusBadge(ctx.username)).hasText("Active");
    }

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

    @Then("the deactivation dialog asks {string}")
    public void deactivationDialogAsks(String message) {
        assertThat(ctx.page.locator(".modal.show")).containsText(message);
        assertThat(ctx.page.locator(".modal.show"))
                .containsText("Are you sure you want to deactivate " + ctx.username + "?");
    }

    @Then("the Users table has the expected columns and does not show the admin")
    public void usersTableHasExpectedColumnsAndNoAdmin() {
        assertThat(new AdminUsersPage(ctx.page).headers())
                .containsText(new String[] {
                    "Username", "Full Name", "Email", "Registered Date", "Status", "Action"
                });
        List<String> usernames = ctx.page.locator("tbody tr td:first-child").allInnerTexts();
        assertFalse(usernames.stream().anyMatch(Config.ADMIN_USER::equalsIgnoreCase));
    }

    @Then("only the inactive client is listed")
    public void onlyInactiveClientIsListed() {
        Locator rows = ctx.page.locator("tbody tr");
        assertTrue(rows.count() > 0);
        assertThat(exactUsernameCell(ctx.username)).hasCount(1);
        assertThat(exactUsernameCell(ctx.otherUsername)).hasCount(0);
        for (int i = 0; i < rows.count(); i++) {
            assertThat(rows.nth(i).locator(".badge")).hasText("Inactive");
        }
    }

    @Then("the admin login page is shown instead of the Users page")
    public void adminLoginPageIsShownInsteadOfUsersPage() {
        assertThat(ctx.page).hasURL(Pattern.compile(".*/admin/login.*"));
        assertThat(ctx.page.locator("tbody tr")).hasCount(0);
    }

    @Then("the client is redirected to the Plant Catalog")
    public void clientIsRedirectedToPlantCatalog() {
        assertThat(ctx.page).hasURL(Pattern.compile(".*/client/plants.*"));
        assertThat(ctx.page.locator("body")).containsText("Plant");
        assertThat(ctx.page.locator("input[name='fullName'], #fullName")).hasCount(0);
    }

    @Then("the client is logged out with the inactive-account message")
    public void clientIsLoggedOutWithInactiveMessage() {
        assertThat(ctx.page).hasURL(Pattern.compile(".*/client/login.*"));
        assertThat(new ClientLoginPage(ctx.page).message())
                .containsText("Your account is inactive. Please contact support.");
    }

    private void createUniqueClient() {
        ctx.username = Data.unique("m5u_");
        ctx.password = PASSWORD;
    }

    private void submitRegistration(String username, String email, String password,
                                    String confirmation) {
        fillRegistrationField("fullName", "Member Five");
        fillRegistrationField("email", email);
        fillRegistrationField("username", username);
        fillRegistrationField("password", password);
        fillRegistrationField("confirmPassword", confirmation);
        ctx.page.locator("button[type=submit]").click();
    }

    private void fillRegistrationField(String name, String value) {
        ctx.page.locator("input[name='" + name + "'], #" + name).first().fill(value);
    }

    private static Map<String, Object> registration(String fullName, String email, String username,
                                                     String password, String confirmation) {
        Map<String, Object> body = new HashMap<>();
        body.put("fullName", fullName);
        body.put("email", email);
        body.put("username", username);
        body.put("password", password);
        body.put("confirmPassword", confirmation);
        return body;
    }

    private int findUserId(String username) {
        return usersBySearch(username).then().statusCode(200)
                .extract().path("data.content[0].id");
    }

    private Response usersBySearch(String username) {
        String encoded = URLEncoder.encode(username, StandardCharsets.UTF_8);
        return ApiClient.get("/api/admin/users?search=" + encoded, ctx.adminToken());
    }

    private long exactUserCount(String username) {
        List<String> usernames = usersBySearch(username).then().statusCode(200)
                .extract().jsonPath().getList("data.content.username");
        return usernames.stream().filter(username::equalsIgnoreCase).count();
    }

    private Response usersBySearchAndStatus(String username, String status) {
        String encoded = URLEncoder.encode(username, StandardCharsets.UTF_8);
        return ApiClient.get("/api/admin/users?search=" + encoded + "&status=" + status,
                ctx.adminToken());
    }

    private Locator exactUsernameCell(String username) {
        return ctx.page.getByText(username, new Page.GetByTextOptions().setExact(true));
    }

    private String adminApiStatus() {
        return adminApiStatus(ctx.username);
    }

    private String adminApiStatus(String username) {
        return usersBySearch(username).then().statusCode(200)
                .extract().path("data.content[0].status");
    }
}
