package com.group.steps;

import com.group.pages.ClientLoginPage;
import com.microsoft.playwright.options.SelectOption;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;


import static org.junit.jupiter.api.Assertions.*;
import com.group.support.Data;
import io.cucumber.java.en.Given;
import io.restassured.response.Response;
import java.util.*;
import java.time.Instant;
import java.math.BigDecimal;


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

    // M6_API_001 - M6_API_006: Plant Details

    @When("a guest requests the created plant details")
    public void guestRequestsCreatedPlantDetails() {
        ctx.lastResponse = ApiClient.get(
                "/api/client/public/plants/" + ctx.plantId, null);
    }

    @Then("the plant details match the created plant with price {int}")
    public void verifyCreatedPlantDetails(int price) {
        assertEquals(true,
                ctx.lastResponse.jsonPath().getBoolean("success"));

        assertEquals(ctx.plantId,
                ctx.lastResponse.jsonPath().getInt("data.id"));

        assertEquals(ctx.plantName,
                ctx.lastResponse.jsonPath().getString("data.name"));

        assertEquals((double) price,
                ctx.lastResponse.jsonPath().getDouble("data.price"),
                0.001);

        String suffix = ctx.plantName.substring(
                Math.max(0, ctx.plantName.length() - 6));

        assertEquals("M" + suffix + " > S" + suffix,
                ctx.lastResponse.jsonPath().getString("data.categoryPath"));
    }

    @Then("the plant details have stock status {string}")
    public void verifyDetailsStockStatus(String expected) {
        assertEquals(expected,
                ctx.lastResponse.jsonPath().getString("data.stockStatus"));
    }

    @Then("the plant details have stock label {string}")
    public void verifyDetailsStockLabel(String expected) {
        assertEquals(expected,
                ctx.lastResponse.jsonPath().getString("data.stockLabel"));
    }

    @Then("the plant details allow buying {word}")
    public void verifyDetailsCanBuy(String expected) {
        assertEquals(Boolean.parseBoolean(expected),
                ctx.lastResponse.jsonPath().getBoolean("data.canBuy"));
    }

    @Then("the plant details show available quantity {int}")
    public void verifyAvailableQuantity(int expected) {
        assertEquals(expected,
                ctx.lastResponse.jsonPath().getInt("data.availableQuantity"));
    }

    @Then("the exact stock quantity is hidden in plant details")
    public void verifyHiddenQuantity() {
        org.junit.jupiter.api.Assertions.assertNull(
                ctx.lastResponse.jsonPath().get("data.availableQuantity"));
    }

    @Then("the plant details request is unsuccessful")
    public void verifyUnsuccessfulPlantDetails() {
        assertEquals(false,
                ctx.lastResponse.jsonPath().getBoolean("success"));

        org.junit.jupiter.api.Assertions.assertNull(
                ctx.lastResponse.jsonPath().get("data"));
    }


    // ------------------------------------------------------------
    // M6_API_007 - M6_API_015: My Purchases
    // ------------------------------------------------------------

    private static final String PURCHASES_API = "/api/client/purchases";
    private static final String M6_PASSWORD = "Plant@123";

    private String m6Token;
    private String m6Query;
    private int foreignPlantId;
    private int ownPlantId;

    private final List<M6Purchase> preparedPurchases = new ArrayList<>();

    private record M6Purchase(
            int plantId,
            String plantName,
            int quantity,
            int unitPrice,
            Instant beforePurchase,
            Instant afterPurchase) {
    }

    private M6Purchase m6CreatePurchase(
            String token, int quantity, int price) {

        String plantName = Data.unique("M6Plant");
        int plantId = ApiClient.createPlant(
                ctx.adminToken(), plantName, price, 20);

        Instant before = Instant.now();

        ApiClient.post(PURCHASES_API,
                Map.of("plantId", plantId, "quantity", quantity),
                token)
                .then().statusCode(201);

        Instant after = Instant.now();

        return new M6Purchase(
                plantId, plantName, quantity, price, before, after);
    }


    private String m6CreateFreshClient() {
        String username = Data.unique("m6").toLowerCase(Locale.ROOT);
        m6FreshUsername = username;

        // Register through the UI to avoid the existing BUG-001.
        try (var playwright = com.microsoft.playwright.Playwright.create()) {
            var browser = playwright.chromium().launch();

            try {
                var page = browser.newPage();

                page.navigate(Config.BASE_URL + "/client/register");

                page.locator("#fullName").fill("Automation Client");
                page.locator("#email").fill(username + "@example.com");
                page.locator("#username").fill(username);
                page.locator("#password").fill(M6_PASSWORD);
                page.locator("#confirmPassword").fill(M6_PASSWORD);

                page.locator("#register-submit").click();

                page.waitForURL("**/client/login**");

            } finally {
                browser.close();
            }
        }

        Response login = ApiClient.login(
                "client", username, M6_PASSWORD);

        assertEquals(200, login.statusCode(),
                "Fresh client login failed: " + login.asString());

        String token = login.jsonPath().getString("data.token");

        assertNotNull(token, "Client authentication token is missing");

        return token;
    }

    @Given("M6 uses an authenticated client token")
    public void m6UseClientToken() {
        m6Token = ctx.clientToken();
    }

    @Given("M6 prepares three purchases with different prices and quantities")
    public void m6PrepareThreePurchases() {
        m6Token = ctx.clientToken();

        preparedPurchases.add(m6CreatePurchase(m6Token, 2, 500));
        preparedPurchases.add(m6CreatePurchase(m6Token, 1, 350));
        preparedPurchases.add(m6CreatePurchase(m6Token, 3, 650));
    }

    @Given("M6 prepares a new client with no purchases")
    public void m6PrepareEmptyClient() {
        // Create a purchase belonging to another client.
        m6CreatePurchase(ctx.clientToken(), 1, 500);

        // This new client has never purchased anything.
        m6Token = m6CreateFreshClient();
    }

    @Given("M6 prepares separate purchases for two clients")
    public void m6PrepareSeparatePurchases() {
        m6Token = ctx.clientToken();

        M6Purchase own = m6CreatePurchase(m6Token, 2, 500);
        ownPlantId = own.plantId();

        String secondToken = m6CreateFreshClient();

        M6Purchase foreign = m6CreatePurchase(secondToken, 1, 450);
        foreignPlantId = foreign.plantId();
    }

    @When("M6 requests purchases with query {string}")
    public void m6RequestPurchases(String query) {
        m6Query = query;

        String path = PURCHASES_API;

        if (!query.isEmpty()) {
            path += "?" + query;
        }

        ctx.lastResponse = ApiClient.get(path, m6Token);
    }

    @When("M6 requests purchases without authentication")
    public void m6RequestWithoutToken() {
        ctx.lastResponse = ApiClient.get(PURCHASES_API, null);
    }

    @When("M6 requests purchases using an admin token")
    public void m6RequestAsAdmin() {
        ctx.lastResponse = ApiClient.get(
                PURCHASES_API, ctx.adminToken());
    }

    private List<Map<String, Object>> m6PurchaseRows() {
        List<Map<String, Object>> rows =
                ctx.lastResponse.jsonPath().getList("data.content");

        assertNotNull(rows, "Purchase list is missing");
        return rows;
    }

    private List<Map<String, Object>> m6AllPurchaseRows() {
        List<Map<String, Object>> rows =
                new ArrayList<>(m6PurchaseRows());

        int totalPages =
                ctx.lastResponse.jsonPath().getInt("data.totalPages");

        for (int page = 2; page <= totalPages; page++) {
            String query = m6Query.replaceFirst(
                    "(^|&)page=1(&|$)",
                    "$1page=" + page + "$2");

            Response response = ApiClient.get(
                    PURCHASES_API + "?" + query, m6Token);

            assertEquals(200, response.statusCode());

            List<Map<String, Object>> nextRows =
                    response.jsonPath().getList("data.content");

            assertNotNull(nextRows);
            rows.addAll(nextRows);
        }

        return rows;
    }

    private Map<String, Object> m6FindPurchase(
            List<Map<String, Object>> rows, int plantId) {

        return rows.stream()
                .filter(row -> ((Number) row.get("plantId"))
                        .intValue() == plantId)
                .findFirst()
                .orElseThrow(() -> new AssertionError(
                        "Expected purchase not found for plant " + plantId));
    }

    private BigDecimal m6Decimal(Object value) {
        return new BigDecimal(String.valueOf(value));
    }

    @Then("M6 verifies the prepared purchase information")
    public void m6VerifyPurchaseInformation() {
        assertTrue(ctx.lastResponse.jsonPath().getBoolean("success"));

        List<Map<String, Object>> rows = m6AllPurchaseRows();

        for (M6Purchase expected : preparedPurchases) {
            Map<String, Object> actual =
                    m6FindPurchase(rows, expected.plantId());

            assertEquals(expected.plantName(),
                    actual.get("plantName"));

            assertEquals(expected.quantity(),
                    ((Number) actual.get("quantity")).intValue());

            assertEquals(0, m6Decimal(actual.get("unitPrice"))
                    .compareTo(BigDecimal.valueOf(expected.unitPrice())));

            int expectedTotal =
                    expected.quantity() * expected.unitPrice();

            assertEquals(0, m6Decimal(actual.get("totalPrice"))
                    .compareTo(BigDecimal.valueOf(expectedTotal)));

            Instant purchaseDate =
                    Instant.parse(actual.get("purchaseDate").toString());

            assertFalse(purchaseDate.isBefore(
                    expected.beforePurchase().minusSeconds(5)));

            assertFalse(purchaseDate.isAfter(
                    expected.afterPurchase().plusSeconds(5)));
        }
    }

    @Then("M6 verifies an empty purchase history")
    public void m6VerifyEmptyHistory() {
        assertTrue(ctx.lastResponse.jsonPath().getBoolean("success"));

        assertEquals(0,
                ctx.lastResponse.jsonPath().getInt("data.totalElements"),
                "A client with no purchases must have zero records");

        assertTrue(m6PurchaseRows().isEmpty(),
                "The new client must not see other clients' purchases");
    }

    @Then("M6 verifies purchase access was rejected")
    public void m6VerifyRejectedAccess() {
        assertFalse(ctx.lastResponse.jsonPath().getBoolean("success"));

        assertNull(ctx.lastResponse.jsonPath().get("data"),
                "Unauthorized requests must not return purchase data");
    }

    @Then("M6 verifies that the other client's purchase is excluded")
    public void m6VerifyPurchaseIsolation() {
        List<Map<String, Object>> rows = m6AllPurchaseRows();

        m6FindPurchase(rows, ownPlantId);

        boolean containsForeignPurchase = rows.stream()
                .anyMatch(row -> ((Number) row.get("plantId"))
                        .intValue() == foreignPlantId);

        assertFalse(containsForeignPurchase,
                "BUG-007: Another client's purchase was returned");
    }

    @Then("M6 verifies purchases are sorted by {string} in {string} order")
    public void m6VerifyPurchaseSorting(String field, String direction) {
        List<Map<String, Object>> rows = m6AllPurchaseRows();

        assertTrue(rows.size() >= 3,
                "At least three purchase records are required");

        for (M6Purchase purchase : preparedPurchases) {
            m6FindPurchase(rows, purchase.plantId());
        }

        for (int i = 1; i < rows.size(); i++) {
            BigDecimal previous =
                    m6Decimal(rows.get(i - 1).get(field));

            BigDecimal current =
                    m6Decimal(rows.get(i).get(field));

            if ("asc".equals(direction)) {
                assertTrue(previous.compareTo(current) <= 0,
                        field + " must be sorted in ascending order");
            } else {
                assertTrue(previous.compareTo(current) >= 0,
                        field + " must be sorted in descending order");
            }
        }
    }


    // ------------------------------------------------------------
    // M6_UI_001 - M6_UI_015
    // ------------------------------------------------------------

    private String m6FreshUsername;
    private String catalogPrefix;
    private int catalogCategoryId;
    private String previousCatalogUrl;
    private List<String> previousCatalogNames;
    private int invalidUrlsChecked;
    private M6Purchase historicalPurchase;

    private static final DateTimeFormatter SL_DATE =
            DateTimeFormatter.ofPattern(
                    "dd MMM uuuu, HH:mm", Locale.ENGLISH)
                    .withZone(ZoneId.of("Asia/Colombo"));

    private String m6Money(int amount) {
        return String.format(Locale.US, "%,.2f", (double) amount);
    }

    @When("M6 opens the created plant details page")
    public void m6OpenPlantDetails() {
        ctx.page.navigate(Config.BASE_URL
                + "/client/plants/" + ctx.plantId);

        assertThat(ctx.page.locator("#plant-details")).isVisible();
    }

    @Then("M6 verifies the plant details with price {int}")
    public void m6VerifyPlantDetails(int price) {
        assertThat(ctx.page.locator("#plant-name"))
                .hasText(ctx.plantName);

        String suffix = ctx.plantName.substring(
                Math.max(0, ctx.plantName.length() - 6));

        assertThat(ctx.page.locator("#plant-category"))
                .hasText("M" + suffix + " > S" + suffix);

        assertThat(ctx.page.locator("#plant-price"))
                .hasText(m6Money(price));

        assertThat(ctx.page.locator("#plant-details"))
                .containsText("Price");

        assertThat(ctx.page.locator("#plant-details"))
                .containsText("Availability");

        assertThat(ctx.page)
                .hasTitle(ctx.plantName + " | QA Training App");
    }

    @Then("M6 verifies the details badge {string} with buying {word}")
    public void m6VerifyDetailsBadge(String badge, String state) {
        Locator stockBadge = ctx.page.locator("#stock-badge");

        assertThat(stockBadge).hasText(badge);

        String expectedColor;

        if ("Out of Stock".equals(badge)) {
            expectedColor = "danger";
        } else if (badge.startsWith("Only")) {
            expectedColor = "orange";
        } else {
            expectedColor = "success";
        }

        assertThat(stockBadge).hasClass(
                Pattern.compile(".*" + expectedColor + ".*"));

        if ("enabled".equals(state)) {
            assertThat(ctx.page.locator("#buy-button")).isEnabled();
        } else {
            assertThat(ctx.page.locator("#buy-button")).isDisabled();
        }
    }

    @Then("M6 verifies Buy opens the selected plant purchase page")
    public void m6VerifyBuyNavigation() {
        ctx.page.locator("#buy-button").click();

        assertThat(ctx.page).hasURL(
                Pattern.compile(".*/client/plants/"
                        + ctx.plantId + "/buy.*"));
    }

    @When("M6 opens invalid plant details URLs")
    public void m6OpenInvalidPlantDetails() {
        for (String id : List.of("999999", "abc")) {
            ctx.page.navigate(Config.BASE_URL + "/client/plants/" + id);

            assertThat(ctx.page.locator("#plant-not-found"))
                    .isVisible();

            assertThat(ctx.page.getByTestId("not-found-message"))
                    .hasText("Plant not found");

            assertThat(ctx.page.locator("#plant-not-found"))
                    .containsText(
                            "The plant may have been removed or the link is incorrect.");

            invalidUrlsChecked++;
        }
    }

    @Then("M6 verifies both invalid plant URLs were handled")
    public void m6VerifyInvalidUrls() {
        assertEquals(2, invalidUrlsChecked);
    }

    @Given("M6 prepares thirteen matching catalog plants")
    public void m6PrepareCatalogPlants() {
        catalogPrefix = Data.unique("m6back")
                .toLowerCase(Locale.ROOT);

        catalogCategoryId = ApiClient.createSubCategory(
                ctx.adminToken(), Data.unique("M6B"));

        for (int i = 1; i <= 13; i++) {
            ApiClient.post("/api/admin/plants",
                    Map.of(
                            "name", catalogPrefix + i,
                            "categoryId", catalogCategoryId,
                            "price", 100 + i,
                            "quantity", 10
                    ),
                    ctx.adminToken())
                    .then().statusCode(201);
        }
    }

    private Locator m6CatalogPlantLinks() {
        return ctx.page.locator(
                "#plant-grid a[href*='/client/plants/']:not([href*='/buy'])");
    }

    @When("M6 filters the catalog and opens a plant from page two")
    public void m6FilterCatalog() {
        ctx.page.navigate(Config.BASE_URL + "/client/plants");

        ctx.page.locator("#search").fill(catalogPrefix);

        ctx.page.locator("#categoryId").selectOption(
                String.valueOf(catalogCategoryId));

        Locator sort = ctx.page.locator("#sort");

        String descendingValue = null;

        for (Locator option : sort.locator("option").all()) {
            String label = option.innerText().toLowerCase(Locale.ROOT);
            String value = option.getAttribute("value");

            if ((label.contains("price")
                    && (label.contains("high") || label.contains("desc")))
                    || (value != null
                    && value.toLowerCase(Locale.ROOT).contains("price")
                    && value.toLowerCase(Locale.ROOT).contains("desc"))) {
                descendingValue = value;
                break;
            }
        }

        assertNotNull(descendingValue, "Descending price sort is missing");

        sort.selectOption(descendingValue);

        ctx.page.getByTestId("catalog-search-button").click();

        assertThat(ctx.page.locator("#list-summary"))
                .containsText("13");

        ctx.page.locator("#pagination")
                .getByText(Pattern.compile("Next", Pattern.CASE_INSENSITIVE))
                .first().click();

        assertThat(ctx.page).hasURL(
                Pattern.compile(".*[?&]page=2(?:&.*)?$"));

        assertThat(m6CatalogPlantLinks().first()).isVisible();

        assertThat(ctx.page.locator("#plant-grid .card")).hasCount(1);
        previousCatalogUrl = ctx.page.url();
        previousCatalogNames = m6CatalogPlantLinks().allTextContents();

        m6CatalogPlantLinks().first().click();

        assertThat(ctx.page.locator("#plant-details")).isVisible();
    }

    @Then("M6 verifies Back to Catalog restores the previous state")
    public void m6VerifyBackToCatalog() {
        ctx.page.locator("#back-to-catalog").click();

        assertThat(ctx.page).hasURL(previousCatalogUrl);

        assertThat(ctx.page.locator("#search")).hasValue(catalogPrefix);

        assertThat(ctx.page.locator("#categoryId"))
                .hasValue(String.valueOf(catalogCategoryId));

        assertThat(m6CatalogPlantLinks())
                .hasText(previousCatalogNames.toArray(String[]::new));
    }

    // ------------------------------------------------------------
    // My Purchases UI helpers
    // ------------------------------------------------------------

    private void m6LoginFreshUiClient() {
        m6Token = m6CreateFreshClient();

        ClientLoginPage login = new ClientLoginPage(ctx.page);
        login.open();
        login.login(m6FreshUsername, M6_PASSWORD);

        assertThat(ctx.page).hasURL(
                Pattern.compile(".*/client/plants.*"));
    }

    private Locator m6UiPurchaseRows() {
        return ctx.page.locator("#purchases-body tr:has(td a)");
    }

    private Locator m6UiPurchaseRow(String plantName) {
        return m6UiPurchaseRows().filter(
                new Locator.FilterOptions().setHasText(plantName));
    }


    private Locator m6PurchaseHeader(String name) {
        return ctx.page.locator("#purchases-table thead th")
                .filter(new Locator.FilterOptions()
                        .setHasText(name))
                .first();
    }

    private String m6ExpectedPurchaseTime(M6Purchase purchase) {
        Response response = ApiClient.get(
                PURCHASES_API
                        + "?page=1&size=100&sortBy=purchaseDate&sortDir=desc",
                m6Token);

        assertEquals(200, response.statusCode());

        List<Map<String, Object>> records =
                response.jsonPath().getList("data.content");

        Map<String, Object> record =
                m6FindPurchase(records, purchase.plantId());

        return SL_DATE.format(
                Instant.parse(record.get("purchaseDate").toString()));
    }

    private void m6VerifyUiPurchaseAmounts(M6Purchase purchase) {
        Locator row = m6UiPurchaseRow(purchase.plantName());

        assertThat(row).hasCount(1);

        assertThat(row.locator("td").nth(0))
                .hasText(purchase.plantName());

        assertThat(row.locator("td").nth(1))
                .hasText(String.valueOf(purchase.quantity()));

        assertThat(row.locator("td").nth(2))
                .hasText(m6Money(purchase.unitPrice()));

        assertThat(row.locator("td").nth(3))
                .hasText(m6Money(
                        purchase.quantity() * purchase.unitPrice()));

        assertThat(row.locator("td").nth(0).locator("a"))
                .hasAttribute(
                        "href", "/client/plants/" + purchase.plantId());
    }

    @Given("M6 prepares UI purchases belonging to different clients")
    public void m6PrepareUiIsolation() {
        m6LoginFreshUiClient();

        preparedPurchases.add(m6CreatePurchase(m6Token, 2, 500));
        preparedPurchases.add(m6CreatePurchase(m6Token, 3, 650));

        M6Purchase foreign = m6CreatePurchase(
                ctx.clientToken(), 1, 450);

        foreignPlantId = foreign.plantId();
    }

    @When("M6 opens My Purchases")
    public void m6OpenMyPurchases() {
        ctx.page.navigate(Config.BASE_URL + "/client/purchases");

        assertThat(ctx.page.getByTestId("page-title"))
                .hasText("My Purchases");
    }

    @Then("M6 verifies only the client's own purchases are displayed")

    public void m6VerifyUiIsolation() {
        assertThat(m6UiPurchaseRows().first()).isVisible();

        assertThat(ctx.page.locator(
                "#purchases-body a[href='/client/plants/"
                        + foreignPlantId + "']"))
                .hasCount(0);

        assertThat(m6UiPurchaseRows()).hasCount(2);

        Locator navigation =
                ctx.page.getByTestId("header-my-purchases");

        assertThat(navigation).hasClass(
                Pattern.compile(".*active.*"));

        for (String header : List.of(
                "Plant", "Quantity", "Unit Price",
                "Total Price", "Purchase Date")) {

            assertThat(m6PurchaseHeader(header)).isVisible();
        }

        for (M6Purchase purchase : preparedPurchases) {
            m6VerifyUiPurchaseAmounts(purchase);
        }

        assertThat(ctx.page.locator(
                "#purchases-body a[href='/client/plants/"
                        + foreignPlantId + "']"))
                .hasCount(0);

        assertThat(m6UiPurchaseRows()).hasCount(2);

        for (M6Purchase purchase : preparedPurchases) {
            assertThat(m6UiPurchaseRow(purchase.plantName())
                    .locator("td").nth(4))
                    .hasText(m6ExpectedPurchaseTime(purchase));
        }

        M6Purchase first = preparedPurchases.getFirst();

        m6UiPurchaseRow(first.plantName()).locator("a")
                .first().click();

        assertThat(ctx.page).hasURL(
                Config.BASE_URL + "/client/plants/" + first.plantId());
    }

    @When("M6 opens My Purchases as a guest")
    public void m6OpenGuestPurchases() {
        ctx.page.navigate(Config.BASE_URL + "/client/purchases");
    }

    @Then("M6 verifies the guest login redirect")
    public void m6VerifyGuestRedirect() {
        assertThat(ctx.page).hasURL(
                Pattern.compile(".*/client/login.*"));

        String decoded = java.net.URLDecoder.decode(
                ctx.page.url(), java.nio.charset.StandardCharsets.UTF_8);

        assertTrue(decoded.contains("returnTo=/client/purchases"),
                "Login must preserve the return URL");
    }

    @Given("M6 prepares an empty UI client account")
    public void m6PrepareEmptyUiClient() {
        m6CreatePurchase(ctx.clientToken(), 1, 500);
        m6LoginFreshUiClient();
    }

    @Then("M6 verifies the empty purchase history page")
    public void m6VerifyEmptyUi() {
        assertThat(ctx.page.getByText(
                "You have not made any purchases yet.",
                new Page.GetByTextOptions().setExact(true)))
                .isVisible();

        assertThat(m6UiPurchaseRows()).hasCount(0);

        assertThat(ctx.page.locator("#list-summary")).hasText("");

        assertThat(ctx.page.locator("#pagination"))
                .hasText("");

        ctx.page.getByText("Browse plants",
                new Page.GetByTextOptions().setExact(true)).click();

        assertThat(ctx.page).hasURL(
                Pattern.compile(".*/client/plants.*"));
    }

    @Given("M6 prepares three recent UI purchases")
    public void m6PrepareRecentUiPurchases() {
        m6LoginFreshUiClient();

        preparedPurchases.add(m6CreatePurchase(m6Token, 2, 500));
        preparedPurchases.add(m6CreatePurchase(m6Token, 1, 350));
        preparedPurchases.add(m6CreatePurchase(m6Token, 3, 650));
    }

    @Then("M6 verifies the newest purchases and Sri Lanka time")
    public void m6VerifyRecentPurchases() {
        for (int i = 0; i < preparedPurchases.size(); i++) {
            M6Purchase expected = preparedPurchases.get(
                    preparedPurchases.size() - 1 - i);

            Locator row = m6UiPurchaseRows().nth(i);

            assertThat(row.locator("td").nth(0))
                    .hasText(expected.plantName());

            assertThat(row.locator("td").nth(4))
                    .hasText(m6ExpectedPurchaseTime(expected));
        }
    }

    private void m6CheckPlantNameOrdering(String direction) {
        assertThat(m6UiPurchaseRows().first()).isVisible();

        List<String> names = m6UiPurchaseRows()
                .locator("td:first-child").allTextContents();

        assertTrue(names.size() >= 2);

        for (int i = 1; i < names.size(); i++) {
            int result = names.get(i - 1)
                    .compareToIgnoreCase(names.get(i));

            if ("asc".equals(direction)) {
                assertTrue(result <= 0,
                        "Plant names are not ascending: " + names);
            } else {
                assertTrue(result >= 0,
                        "Plant names are not descending: " + names);
            }
        }
    }


    private void m6ClickPlantSort(String direction) {
        assertThat(m6UiPurchaseRows().first()).isVisible();

        Locator header = m6PurchaseHeader("Plant");

        Locator control = header.locator(
                "button, a, [data-sort], [data-sort-key]");

        Locator clickable = control.count() > 0
                ? control.first()
                : header;

        var response = ctx.page.waitForResponse(
                r -> r.url().contains("/api/client/purchases")
                        && r.request().method().equals("GET"),
                () -> clickable.click());

        assertEquals(200, response.status());

        assertTrue(response.url().contains("sortBy=plantName"),
                "The request must sort by plant name: " + response.url());

        assertTrue(response.url().contains("sortDir=" + direction),
                "Incorrect sort direction: " + response.url());

        List<String> expectedNames =
                io.restassured.path.json.JsonPath.from(response.text())
                        .getList("data.content.plantName");

        assertThat(m6UiPurchaseRows().locator("td:first-child"))
                .hasText(expectedNames.toArray(String[]::new));

        m6CheckPlantNameOrdering(direction);
    }

    @Then("M6 verifies Plant sorting in both directions and after refresh")
    public void m6VerifyUiSorting() {
        m6ClickPlantSort("asc");
        m6ClickPlantSort("desc");

        String sortedUrl = ctx.page.url();

        List<String> names = m6UiPurchaseRows()
                .locator("td:first-child").allTextContents();

        ctx.page.reload();

        assertThat(ctx.page).hasURL(sortedUrl);

        assertThat(m6UiPurchaseRows().locator("td:first-child"))
                .hasText(names.toArray(String[]::new));

        m6CheckPlantNameOrdering("desc");
    }

    @Given("M6 prepares twelve purchases for a new client")
    public void m6PrepareTwelvePurchases() {
        m6LoginFreshUiClient();

        for (int i = 0; i < 12; i++) {
            preparedPurchases.add(
                    m6CreatePurchase(m6Token, 1, 100 + i));
        }
    }

    @Then("M6 verifies purchase pagination")
    public void m6VerifyUiPagination() {
        assertThat(m6UiPurchaseRows()).hasCount(10);

        assertThat(ctx.page.locator("#list-summary"))
                .hasText(Pattern.compile(
                        "Showing 1[–-]10 of 12 purchases"));

        List<String> firstPage = m6UiPurchaseRows().allTextContents();

        ctx.page.locator("#pagination")
                .getByText(Pattern.compile("Next", Pattern.CASE_INSENSITIVE))
                .first().click();

        assertThat(ctx.page).hasURL(
                Pattern.compile(".*[?&]page=2(?:&.*)?$"));

        assertThat(m6UiPurchaseRows()).hasCount(2);

        assertThat(ctx.page.locator("#list-summary"))
                .hasText(Pattern.compile(
                        "Showing 11[–-]12 of 12 purchases"));

        List<String> secondPage = m6UiPurchaseRows().allTextContents();

        for (String row : secondPage) {
            assertFalse(firstPage.contains(row),
                    "Duplicate purchase detected across pages");
        }

        String pageTwoUrl = ctx.page.url();

        ctx.page.reload();

        assertThat(ctx.page).hasURL(pageTwoUrl);

        assertThat(m6UiPurchaseRows())
                .hasText(secondPage.toArray(String[]::new));

        ctx.page.locator("#pagination")
                .getByText(Pattern.compile("Previous", Pattern.CASE_INSENSITIVE))
                .first().click();

        assertThat(m6UiPurchaseRows())
                .hasText(firstPage.toArray(String[]::new));
    }

    private boolean m6HeaderIsSortable(Locator header) {
        String html = header.evaluate("e => e.outerHTML")
                .toString().toLowerCase(Locale.ROOT);

        return html.contains("data-sort")
                || html.contains("sortable")
                || html.contains("sort-link")
                || html.contains("<button")
                || html.contains("<a ");
    }

    @Then("M6 verifies purchase history is read-only")
    public void m6VerifyReadOnly() {
        assertThat(m6UiPurchaseRows().first()).isVisible();

        assertThat(ctx.page.locator("#purchases-table")
                .getByText("Edit",
                        new Locator.GetByTextOptions().setExact(true)))
                .hasCount(0);

        assertThat(ctx.page.locator("#purchases-table")
                .getByText("Cancel",
                        new Locator.GetByTextOptions().setExact(true)))
                .hasCount(0);

        assertThat(ctx.page.locator(
                "input[type='search'], #filter-form"))
                .hasCount(0);

        assertFalse(m6HeaderIsSortable(m6PurchaseHeader("Unit Price")),
                "Unit Price must not be sortable");

        for (String header : List.of(
                "Plant", "Quantity", "Total Price", "Purchase Date")) {

            assertTrue(m6HeaderIsSortable(m6PurchaseHeader(header)),
                    header + " must be sortable");
        }

        assertThat(m6UiPurchaseRows().first()
                .locator("td:first-child a")).isVisible();
    }

    @Given("M6 prepares a purchase and updates the plant price")
    public void m6PrepareHistoricalPrice() {
        m6LoginFreshUiClient();

        historicalPurchase = m6CreatePurchase(m6Token, 2, 500);

        int plantId = historicalPurchase.plantId();

        Response plantResponse = ApiClient.get(
                "/api/admin/plants/" + plantId,
                ctx.adminToken());

        assertEquals(200, plantResponse.statusCode());

        int categoryId =
                plantResponse.jsonPath().getInt("data.categoryId");

        int currentStock =
                plantResponse.jsonPath().getInt("data.quantity");

        ApiClient.put("/api/admin/plants/" + plantId,
                Map.of(
                        "name", historicalPurchase.plantName(),
                        "categoryId", categoryId,
                        "price", 600,
                        "quantity", currentStock
                ),
                ctx.adminToken())
                .then().statusCode(200);

        Response updated = ApiClient.get(
                "/api/admin/plants/" + plantId,
                ctx.adminToken());

        assertEquals(200, updated.statusCode());

        assertEquals(600.0,
                updated.jsonPath().getDouble("data.price"), 0.001);
    }

    @Then("M6 verifies the original purchase price remains unchanged")
    public void m6VerifyHistoricalPrice() {
        m6VerifyUiPurchaseAmounts(historicalPurchase);

        Locator row = m6UiPurchaseRow(historicalPurchase.plantName());

        assertThat(row.locator("td").nth(2)).hasText("500.00");
        assertThat(row.locator("td").nth(3)).hasText("1,000.00");
    }

}
