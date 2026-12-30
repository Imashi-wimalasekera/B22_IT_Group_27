package com.group.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.group.api.ApiClient;
import com.group.config.Config;
import com.group.support.Data;
import com.group.support.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.Map;
import java.util.List;
import java.util.regex.Pattern;

/** Member 2: Dashboard and Category Management (API + UI). */
public class M2CategorySteps {
    private final TestContext ctx;

    public M2CategorySteps(TestContext ctx) {
        this.ctx = ctx;
    }

    // ------------------------------------------------------------ API

    @Given("a main category exists")
    public void aMainCategoryExists() {
        ctx.categoryName = Data.unique("Cat");
        ctx.categoryId = ApiClient.createMainCategory(ctx.adminToken(), ctx.categoryName);
    }

    @When("the admin creates a main category with a unique name")
    public void createWithUniqueName() {
        ctx.categoryName = Data.unique("Cat");
        ctx.lastResponse = ApiClient.post("/api/admin/categories",
                Map.of("name", ctx.categoryName), ctx.adminToken());
    }

    @When("the admin creates a main category named {string}")
    public void createNamed(String name) {
        ctx.lastResponse = ApiClient.post("/api/admin/categories",
                Map.of("name", name), ctx.adminToken());
    }

    @When("the admin creates a main category with the same name in upper case")
    public void createSameNameUpperCase() {
        ctx.lastResponse = ApiClient.post("/api/admin/categories",
                Map.of("name", ctx.categoryName.toUpperCase()), ctx.adminToken());
    }

    @Then("the created category has the name that was sent")
    public void createdCategoryHasTheName() {
        assertEquals(ctx.categoryName, ctx.lastResponse.jsonPath().getString("data.name"));
    }

    @Then("the response data field {string} is {string}")
    public void responseDataFieldIs(String field, String value) {
        assertEquals(value, String.valueOf(ctx.lastResponse.jsonPath().get("data." + field)));
    }

    @Given("two main categories exist")
    public void twoMainCategoriesExist() {
        ctx.categoryId = ApiClient.createMainCategory(ctx.adminToken(), Data.unique("Main"));
        ctx.categoryName = Data.unique("Main");
        ctx.categoryIds = List.of(ctx.categoryId,
                ApiClient.createMainCategory(ctx.adminToken(), ctx.categoryName));
    }

    @When("the admin creates a sub-category named {string} under the second main category")
    public void createSubUnderSecond(String name) {
        ctx.lastResponse = ApiClient.post("/api/admin/categories",
                Map.of("name", name, "parentId", ctx.categoryIds.get(1)), ctx.adminToken());
    }

    @When("the admin creates a sub-category named {string} under it")
    public void createSubUnderIt(String name) {
        ctx.lastResponse = ApiClient.post("/api/admin/categories",
                Map.of("name", name, "parentId", ctx.categoryId), ctx.adminToken());
    }

    @Then("the response data field {string} is the created main category id")
    public void parentIsCreatedMain(String field) {
        assertEquals(ctx.categoryId, ctx.lastResponse.jsonPath().getInt("data." + field));
    }

    @Given("a main category with a sub-category exists")
    public void mainWithSubExists() {
        ctx.categoryId = ApiClient.createMainCategory(ctx.adminToken(), Data.unique("Main"));
        ApiClient.post("/api/admin/categories", Map.of("name", Data.unique("Sub"),
                "parentId", ctx.categoryId), ctx.adminToken()).then().statusCode(201);
    }

    @When("the admin deletes that main category")
    public void deleteThatCategory() {
        ctx.lastResponse = ApiClient.delete("/api/admin/categories/" + ctx.categoryId, ctx.adminToken());
    }

    @When("the admin requests category id {int}")
    public void getCategory(int id) {
        ctx.lastResponse = ApiClient.get("/api/admin/categories/" + id, ctx.adminToken());
    }

    // ------------------------------------------------------------ UI

    @When("the admin opens the Add Category page")
    public void openAddCategory() {
        ctx.page.navigate(Config.BASE_URL + "/admin/categories/add");
    }

    @When("the admin saves the category with the name {string}")
    public void saveWithName(String name) {
        ctx.page.locator("input[type=text]").fill(name);
        ctx.page.locator("button[type=submit]").click();
    }

    @When("the admin saves a new main category with a unique name")
    public void saveWithUniqueName() {
        saveWithName(Data.unique("Cat"));
    }

    @When("the admin clicks View users on the Dashboard")
    public void clickViewUsers() {
        ctx.page.locator("a:has-text('View users')").click();
    }

    @Then("the Users page is shown")
    public void theUsersPageIsShown() {
        assertThat(ctx.page).hasURL(Pattern.compile(".*/admin/users.*"));
    }
}
