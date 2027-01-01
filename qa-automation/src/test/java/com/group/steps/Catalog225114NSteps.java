package com.group.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.group.api.ApiClient;
import com.group.pages.Catalog225114NPage;
import com.group.support.Catalog225114NFixture;
import com.group.support.TestContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.PlaywrightException;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import io.restassured.path.json.config.JsonPathConfig;
import io.restassured.response.Response;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class Catalog225114NSteps {
    private static final String PLANTS = "/api/client/public/plants";
    private static final String CATEGORIES = "/api/client/public/categories";
    private static final Map<String, String> BADGE_COLORS = Map.of(
            "red", "rgb(220, 53, 69)", "orange", "rgb(253, 126, 20)", "green", "rgb(25, 135, 84)");

    private final TestContext ctx;
    private final Catalog225114NFixture fixture;
    private Scenario scenario;
    private Catalog225114NPage catalog;
    private Response guestResponse;
    private String pageBeforeBuy;
    private boolean buyDisabledBeforeClick;

    public Catalog225114NSteps(TestContext ctx, Catalog225114NFixture fixture) {
        this.ctx = ctx;
        this.fixture = fixture;
    }

    @Before("@catalog225114N")
    public void startEvidence(Scenario scenario) {
        this.scenario = scenario;
    }

    @After(value = "@catalog225114N and @ui", order = 10001)
    public void recordBrowserResult(Scenario scenario) {
        if (catalog == null) {
            return;
        }
        try {
            Object cards = catalog.cards().evaluateAll("""
                cards => JSON.stringify(cards.map(card => {
                    const badge = card.querySelector('.stock-badge');
                    const buy = card.querySelector('.btn-buy');
                    return {
                        name: card.querySelector('.plant-name')?.textContent,
                        category: card.querySelector('.plant-category')?.textContent,
                        price: card.querySelector('.plant-price')?.textContent,
                        badge: badge?.textContent,
                        color: badge && getComputedStyle(badge).backgroundColor,
                        buyDisabled: buy?.disabled
                    };
                }))
                """);
            scenario.log("Browser URL: " + ctx.page.url() + "\nCards: " + cards
                    + "\nCatalog message: " + String.join(" ", catalog.empty().allTextContents()));
        } catch (PlaywrightException e) {
            scenario.log("Browser evidence unavailable at " + ctx.page.url() + ": " + e.getMessage());
        }
    }

    @After(value = "@catalog225114N", order = 0)
    public void cleanFixture() throws IOException {
        fixture.close();
    }

    @Given("the isolated 225114N four-plant catalog")
    public void fourPlants() throws IOException {
        fixture.createFourPlants();
    }

    @Given("the isolated 225114N thirteen-plant catalog")
    public void thirteenPlants() throws IOException {
        fixture.createThirteenPlants();
    }

    @When("a guest requests the 225114N public plants without parameters")
    public void publicPlants() {
        logResponse(ApiClient.get(PLANTS, null));
    }

    @When("a guest requests the 225114N public plants with these parameters")
    public void publicPlantsWithParameters(DataTable parameters) {
        logResponse(ApiClient.get(PLANTS, null, parameters.asMap(String.class, String.class)));
    }

    @When("a guest requests the 225114N public plants in category {string}")
    public void publicPlantsByCategory(String category) {
        logResponse(ApiClient.get(PLANTS, null, Map.of("categoryId", fixture.categoryId(category))));
    }

    @When("a guest requests the 225114N public categories")
    public void publicCategories() {
        logResponse(ApiClient.get(CATEGORIES, null));
    }

    @When("the 225114N public plants are requested as a guest and with bearer token {string}")
    public void publicPlantsWithInvalidToken(String token) {
        guestResponse = ApiClient.get(PLANTS, null);
        scenario.log("Guest HTTP " + guestResponse.statusCode() + "\n" + guestResponse.asString());
        logResponse(ApiClient.get(PLANTS, token));
    }

    @Then("the 225114N response reports success")
    public void responseSuccess() {
        assertEquals(Boolean.TRUE, json().get("success"));
    }

    @Then("the 225114N response reports failure")
    public void responseFailure() {
        assertEquals(Boolean.FALSE, json().get("success"));
    }

    @Then("the 225114N public plants are exactly {string}")
    public void unorderedPlants(String names) {
        List<String> actual = json().getList("data.content.name", String.class);
        assertEquals(plantNames(names).stream().sorted().toList(), actual.stream().sorted().toList());
    }

    @Then("the 225114N public plants are in order {string}")
    public void orderedPlants(String names) {
        assertEquals(plantNames(names), json().getList("data.content.name", String.class));
    }

    @Then("the 225114N public plant prices descend as {string}")
    public void orderedPrices(String prices) {
        List<BigDecimal> expected = Arrays.stream(prices.split(", ")).map(BigDecimal::new).toList();
        List<BigDecimal> actual = json().getList("data.content.price", BigDecimal.class);
        assertEquals(expected.stream().map(BigDecimal::stripTrailingZeros).toList(),
                actual.stream().map(BigDecimal::stripTrailingZeros).toList());
    }

    @Then("the 225114N public plant page contains {int} records")
    public void apiPageCount(int size) {
        assertEquals(size, json().getList("data.content").size());
    }

    @Then("the 225114N public plant response is page {int} of {int} with size {int} and {int} total plants")
    public void apiPagination(int page, int pages, int size, int total) {
        assertEquals(page, json().getInt("data.page"), "page");
        assertEquals(pages, json().getInt("data.totalPages"), "totalPages");
        assertEquals(size, json().getInt("data.size"), "size");
        assertEquals(total, json().getInt("data.totalElements"), "totalElements");
    }

    @Then("the 225114N public category hierarchy is alphabetical")
    public void categoryHierarchy(DataTable data) {
        List<PublicCategory> expected = data.cells().stream().map(row -> new PublicCategory(
                fixture.categoryId(row.get(0)), fixture.categoryName(row.get(0)),
                Arrays.stream(row.get(1).split(", ")).map(name -> new PublicSubcategory(
                        fixture.categoryId(name), fixture.categoryName(name))).toList())).toList();
        assertEquals(expected, json().getList("data", PublicCategory.class));
    }

    @Then("the 225114N public plant records equal the guest response")
    public void samePublicRecords() {
        assertEquals(200, guestResponse.statusCode(), "Guest reference response");
        JsonPath guestJson = json(guestResponse);
        assertEquals(Boolean.TRUE, guestJson.get("success"));
        assertEquals(plantNames("Fern Alpha, Fern Beta, Moss Gamma, Rose Delta"),
                guestJson.getList("data.content.name", String.class));
        assertEquals(guestJson.getList("data.content"), json().getList("data.content"));
    }

    @When("the 225114N catalog page is opened")
    public void openCatalog() {
        catalog = new Catalog225114NPage(ctx.page);
        catalog.open();
    }

    @When("the 225114N catalog search is submitted for {string}")
    public void search(String term) {
        catalog.search(term);
    }

    @When("the 225114N catalog is filtered by {string}")
    public void filter(String category) {
        catalog.filter(fixture.categoryId(category));
    }

    @When("the 225114N catalog sort is changed to {string}")
    public void sort(String label) {
        catalog.sort(label);
    }

    @When("page {int} is selected in the 225114N catalog")
    public void selectPage(int page) {
        catalog.pageButton(page).click();
    }

    @When("Buy is attempted on the 225114N card for {string}")
    public void attemptBuy(String plant) {
        pageBeforeBuy = ctx.page.url();
        String name = fixture.plantName(plant);
        buyDisabledBeforeClick = catalog.buy(name).isDisabled();
        scenario.log("Buy disabled before click: " + buyDisabledBeforeClick);
        catalog.tryBuy(name);
    }

    @Then("the 225114N card for {string} shows category {string}, price {string}, a stock badge and Buy")
    public void cardDetails(String plant, String category, String price) {
        String name = fixture.plantName(plant);
        Locator card = catalog.card(name);
        assertThat(card.locator(".plant-name")).isVisible();
        assertThat(card.locator(".plant-name")).hasText(name);
        Locator categoryLabel = card.locator(".plant-category");
        assertThat(categoryLabel).isVisible();
        String path = categoryLabel.innerText();
        assertEquals(fixture.categoryName(category), path.substring(path.lastIndexOf('>') + 1).strip());
        catalogPrice(plant, price);
        Locator stock = card.locator(".stock-badge");
        assertThat(stock).isVisible();
        assertThat(stock).hasText(Pattern.compile("\\S"));
        assertThat(catalog.buy(name)).isVisible();
    }

    @Then("the 225114N catalog cards show only {string}")
    public void unorderedCards(String names) {
        List<String> expected = plantNames(names);
        assertThat(catalog.cards()).hasCount(expected.size());
        for (String name : expected) {
            assertThat(catalog.card(name)).isVisible();
        }
    }

    @Then("the 225114N catalog cards are in order {string}")
    public void orderedCards(String names) {
        assertThat(catalog.names()).hasText(plantNames(names).toArray(String[]::new));
    }

    @Then("the 225114N catalog prices are in order {string}")
    public void catalogPrices(String prices) {
        assertThat(catalog.prices()).hasText(prices.split(", "));
    }

    @Then("the 225114N catalog shows the empty result {string}")
    public void emptyResult(String message) {
        assertThat(catalog.empty()).hasText(message);
        assertThat(catalog.empty()).isVisible();
        assertThat(catalog.cards()).hasCount(0);
    }

    @Then("the 225114N catalog page {int} shows {int} card(s)")
    public void uiPageCount(int page, int count) {
        assertThat(catalog.pageButton(page)).hasAttribute("aria-current", "page");
        assertThat(catalog.cards()).hasCount(count);
    }

    @Then("the 225114N stock badge for {string} is {word} and reads {string}")
    public void stockBadge(String plant, String color, String label) {
        Locator badge = catalog.card(fixture.plantName(plant)).locator(".stock-badge");
        assertThat(badge).isVisible();
        assertThat(badge).hasText(label);
        assertThat(badge).hasCSS("background-color", BADGE_COLORS.get(color));
    }

    @Then("the 225114N catalog stays on the same page with Buy disabled for {string}")
    public void buyDisabled(String plant) {
        assertAll("Buy for " + plant,
                () -> assertTrue(buyDisabledBeforeClick, "Buy must be disabled before the click"),
                () -> assertThat(ctx.page).hasURL(pageBeforeBuy));
    }

    @Then("the 225114N catalog price for {string} is displayed as {string}")
    public void catalogPrice(String plant, String price) {
        Locator amount = catalog.card(fixture.plantName(plant)).locator(".plant-price");
        String currency = "(?:\\p{Sc}|[A-Z]{3})";
        assertThat(amount).isVisible();
        String observed = amount.innerText().strip();
        assertTrue(observed.matches("(?:" + currency + "\\s*)?" + Pattern.quote(price)
                + "(?:\\s*" + currency + ")?"), () -> "Expected price " + price + ", observed " + observed);
    }

    private List<String> plantNames(String names) {
        return Arrays.stream(names.split(", ")).map(fixture::plantName).toList();
    }

    private JsonPath json() {
        return json(ctx.lastResponse);
    }

    private JsonPath json(Response response) {
        return response.jsonPath(new JsonPathConfig().numberReturnType(
                JsonPathConfig.NumberReturnType.BIG_DECIMAL));
    }

    private void logResponse(Response response) {
        ctx.lastResponse = response;
        scenario.log("HTTP " + response.statusCode() + "\n" + response.asString());
    }

    public record PublicCategory(long id, String name, List<PublicSubcategory> subCategories) { }
    public record PublicSubcategory(long id, String name) { }
}
