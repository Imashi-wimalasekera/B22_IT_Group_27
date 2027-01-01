package com.group.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static com.group.steps.Member3TestData.*;

import com.group.config.Config;
import com.group.support.TestContext;
import com.microsoft.playwright.*;
import io.cucumber.java.en.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Pattern;

public class Member3UiSteps {
    private final TestContext ctx;
    private final Member3TestData data;
    private final Page page;

    public Member3UiSteps(TestContext ctx, Member3TestData data) {
        this.ctx = ctx;
        this.data = data;
        this.page = ctx.page;
    }

    private void open(String suffix) {
        if (!data.tracing) data.trace();
        page.navigate(Config.BASE_URL + "/admin/plants" + suffix);
    }

    @When("the admin opens the Add Plant page")
    public void add() {
        open("/add");
    }

    @When("the admin adds a valid plant priced at {string} with quantity {int}")
    public void valid(String price, int quantity) {
        ctx.plantName = data.available(quantity == 1 ? "M3 Max Price" : "M3 Fiddle Leaf");
        fill(ctx.plantName, price, quantity, ctx.subCategoryId);
        Response created = page.waitForResponse(r -> r.url().endsWith(PLANTS)
                && r.request().method().equals("POST"), () -> page.locator("#save-button").click());
        assertEquals(201, created.status());
        // Navigation can discard Chromium's POST body. Resolve the new row after the 201.
        List<Integer> ids = new ArrayList<>();
        for (var plant : data.search(ctx.plantName).required("content")) {
            if (ctx.plantName.equals(plant.path("name").asText())
                    && ctx.subCategoryId == plant.path("categoryId").asInt()
                    && quantity == plant.path("quantity").asInt()
                    && new BigDecimal(price).compareTo(plant.required("price").decimalValue()) == 0) {
                ids.add(plant.required("id").asInt());
            }
        }
        assertEquals(1, ids.size(), "Expected one matching new plant");
        data.owned.push(PLANTS + "/" + ids.getFirst());
    }

    private void fill(String name, String price, int quantity, int category) {
        page.locator("#name").fill(name);
        page.locator("#categoryId").selectOption(String.valueOf(category));
        page.locator("#price").fill(price);
        page.locator("#quantity").fill(String.valueOf(quantity));
    }

    @When("the admin adds a plant named {string} priced at {string} with quantity {int}")
    public void invalid(String name, String price, int quantity) {
        data.baseline(name);
        fill(name, price, quantity, ctx.subCategoryId);
        page.locator("#save-button").click();
    }

    @When("the admin saves the plant form without filling it")
    public void empty() {
        data.baseline("");
        page.locator("#save-button").click();
    }

    @When("the admin submits the duplicate plant name in lower case")
    public void duplicate() {
        data.baseline(ctx.plantName);
        fill(ctx.plantName.toLowerCase(Locale.ROOT), "20.00", 5, ctx.secondSubCategoryId);
        page.locator("#save-button").click();
    }

    private void error(String field, String message) {
        Locator feedback = page.locator("#" + field + "-error");
        assertThat(feedback).isVisible();
        assertThat(feedback).hasText(message);
        assertThat(page.locator("#" + field)).hasClass(Pattern.compile(".*is-invalid.*"));
    }

    @Then("the Add Plant page shows each required plant field error")
    public void required() {
        error("name", "Plant name is required");
        error("categoryId", "Category is required");
        error("price", "Price is required");
        error("quantity", "Quantity is required");
    }

    @Then("the plant name validation message is {string}")
    public void nameError(String message) { error("name", message); }

    @Then("the plant price validation message is {string}")
    public void priceError(String message) { error("price", message); }

    @Then("the plant quantity validation message is {string}")
    public void quantityError(String message) { error("quantity", message); }

    @Then("the category dropdown contains both sub-categories but not the main category")
    public void dropdown() {
        page.locator("#categoryId").click();
        Set<String> subs = new HashSet<>();
        for (var c : data.get(CATEGORIES + "/sub")) subs.add(c.required("name").asText());
        var labels = page.locator("#categoryId option:not([value=''])").allTextContents();
        assertTrue(labels.containsAll(List.of(ctx.subCategoryName, ctx.secondSubCategoryName)));
        assertFalse(labels.contains(ctx.mainCategoryName));
        assertEquals(subs, new HashSet<>(labels));
        page.keyboard().press("Escape");
    }

    private Locator row(String name) {
        return page.locator("#plants-body tr").filter(new Locator.FilterOptions()
                .setHas(page.getByText(name, new Page.GetByTextOptions().setExact(true))));
    }

    private void search(String name) {
        assertThat(page.locator("#list-summary")).isVisible();
        page.locator("#search").fill(name);
        page.waitForResponse(r -> r.url().contains(PLANTS + "?") && r.request().method().equals("GET"),
                () -> page.getByTestId("plant-search-button").click());
    }

    @Then("the Plants page shows the created plant with price {string} and quantity {int}")
    public void created(String price, int quantity) {
        search(ctx.plantName);
        Locator plant = row(ctx.plantName);
        assertThat(plant).containsText(ctx.subCategoryName);
        String displayed = String.format(Locale.US, "%,.2f", new BigDecimal(price));
        assertThat(plant.locator("td").nth(2)).hasText(displayed);
        data.log.append("Displayed price " + displayed + "\n");
        assertThat(plant.locator("td").nth(3)).hasText(Pattern.compile("^" + quantity + "\\s*(Low)?$"));
    }

    @When("the admin edits that plant and changes its price to {string}")
    public void edit(String price) {
        open("");
        search(ctx.plantName);
        row(ctx.plantName).locator(".btn-edit").click();
        assertThat(page).hasURL(Config.BASE_URL + "/admin/plants/edit/" + ctx.plantId);
        assertThat(page.locator("#name")).hasValue(ctx.plantName);
        assertThat(page.locator("#categoryId")).hasValue(String.valueOf(ctx.secondSubCategoryId));
        assertEquals(0, new BigDecimal("25").compareTo(new BigDecimal(page.locator("#price").inputValue())));
        assertThat(page.locator("#quantity")).hasValue("10");
        page.locator("#price").fill(price);
        page.locator("#save-button").click();
    }

    @Then("the Plants page shows the updated plant price {string}")
    public void updated(String price) {
        search(ctx.plantName);
        assertThat(row(ctx.plantName).locator("td").nth(2)).hasText(price);
    }

    @When("the admin opens the edit page for a missing plant")
    public void missing() {
        data.call("GET", PLANTS + "/999999", null);
        assertEquals(404, ctx.lastResponse.statusCode());
        open("/edit/999999");
    }

    @Then("the page displays {string} without a plant edit form")
    public void notFound(String message) {
        assertThat(page.getByTestId("plant-not-found")).isVisible();
        assertThat(page.getByTestId("plant-not-found")).hasText(message);
        assertThat(page.locator("#plant-form")).isHidden();
    }

    @Given("plants exist with quantities 4 and 5")
    public void stocks() {
        ctx.plantName = data.available("M3 Low Four");
        ctx.secondPlantName = data.available("M3 Five Stock");
        for (int q : List.of(4, 5)) {
            data.create(PLANTS, Map.of("name", q == 4 ? ctx.plantName : ctx.secondPlantName,
                    "price", 10, "categoryId", ctx.subCategoryId, "quantity", q));
        }
    }

    @When("the admin opens the Plants page")
    public void list() {
        open("");
        search("M3");
    }

    @Then("only the plant with quantity 4 shows the Low badge")
    public void badges() {
        for (String name : List.of(ctx.plantName, ctx.secondPlantName)) {
            if (!row(name).isVisible()) search(name);
            Locator plant = row(name);
            assertThat(plant).isVisible();
            boolean low = name.equals(ctx.plantName);
            assertThat(plant.locator("td").nth(3)).containsText(low ? "4" : "5");
            assertThat(plant.locator(".badge-low")).hasCount(low ? 1 : 0);
            if (low) assertThat(plant.locator(".badge-low")).hasText("Low");
        }
    }

    @When("the admin deletes that plant and confirms")
    public void delete() {
        open("");
        search(ctx.plantName);
        row(ctx.plantName).locator(".btn-delete").click();
        Locator modal = page.locator(".modal.show");
        assertThat(modal).containsText(ctx.plantName);
        modal.getByText("Delete", new Locator.GetByTextOptions().setExact(true)).click();
    }

    @Then("the Plants page shows {string}")
    public void message(String message) {
        assertThat(page).hasURL(Pattern.compile(".*/admin/plants(?:\\?.*)?$"));
        assertThat(page.locator("#page-alert .alert")).hasText(message);
    }

    @Then("the deleted plant is absent from the plant list")
    public void gone() {
        assertThat(row(ctx.plantName)).hasCount(0);
        data.call("GET", PLANTS + "/" + ctx.plantId, null);
        assertEquals(404, ctx.lastResponse.statusCode());
    }

    @Then("the plant remains in the plant list")
    public void remains() {
        assertThat(row(ctx.plantName)).isVisible();
        assertEquals(ctx.plantName, data.get(PLANTS + "/" + ctx.plantId).required("name").asText());
    }

    @When("the admin selects the main category filter")
    public void filter() {
        open("");
        assertThat(page.locator("#list-summary")).isVisible();
        page.waitForResponse(r -> r.url().contains("categoryId=" + ctx.mainCategoryId),
                () -> page.locator("#categoryId").selectOption(String.valueOf(ctx.mainCategoryId)));
    }

    @Then("both sub-category plants are listed")
    public void filtered() {
        assertThat(row(ctx.plantName)).containsText(ctx.subCategoryName);
        assertThat(row(ctx.secondPlantName)).containsText(ctx.secondSubCategoryName);
    }
}
