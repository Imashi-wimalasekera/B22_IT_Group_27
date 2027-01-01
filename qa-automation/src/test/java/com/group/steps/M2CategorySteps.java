package com.group.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.group.api.ApiClient;
import com.group.config.Config;
import com.group.support.Data;
import com.group.support.TestContext;
import com.microsoft.playwright.Locator;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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

    @Given("two main categories exist")
    public void twoMainCategoriesExist() {
        ctx.categorySearchKey = Data.unique("");
        ctx.categoryName = "A" + ctx.categorySearchKey;
        ctx.updatedCategoryName = "B" + ctx.categorySearchKey;
        int firstId = ApiClient.createMainCategory(ctx.adminToken(), ctx.categoryName);
        int secondId = ApiClient.createMainCategory(ctx.adminToken(), ctx.updatedCategoryName);
        ctx.categoryId = firstId;
        ctx.categoryIds = List.of(firstId, secondId);
    }

    @Given("another main category exists")
    public void anotherMainCategoryExists() {
        int otherId = ApiClient.createMainCategory(ctx.adminToken(), Data.unique("Main"));
        ctx.categoryIds = List.of(ctx.categoryId, otherId);
    }

    @Given("a main category with a sub-category exists")
    public void mainWithSubExists() {
        ctx.categoryName = Data.unique("Main");
        ctx.childCategoryName = Data.unique("Sub");
        ctx.categoryId = ApiClient.createMainCategory(ctx.adminToken(), ctx.categoryName);
        int childId = createSubCategory(ctx.categoryId, ctx.childCategoryName);
        ctx.categoryIds = List.of(ctx.categoryId, childId);
    }

    @When("the admin creates a main category with a unique name")
    public void createWithUniqueName() {
        ctx.categoryName = Data.unique("Cat");
        ctx.lastResponse = ApiClient.post("/api/admin/categories",
                categoryBody(ctx.categoryName, null), ctx.adminToken());
    }

    @When("the admin creates a main category named {string}")
    public void createNamed(String name) {
        ctx.lastResponse = ApiClient.post("/api/admin/categories",
                categoryBody(name, null), ctx.adminToken());
    }

    @When("the admin creates a unique category name with surrounding whitespace")
    public void createUniqueNameWithSurroundingWhitespace() {
        ctx.categoryName = Data.unique("R");
        ctx.lastResponse = ApiClient.post("/api/admin/categories",
                categoryBody("  " + ctx.categoryName + "  ", null), ctx.adminToken());
    }

    @When("the admin creates a main category with the same name in upper case")
    public void createSameNameUpperCase() {
        ctx.lastResponse = ApiClient.post("/api/admin/categories",
                categoryBody(ctx.categoryName.toUpperCase(), null), ctx.adminToken());
    }

    @When("the admin creates a sub-category named {string} under the second main category")
    public void createSubUnderSecond(String name) {
        ctx.lastResponse = ApiClient.post("/api/admin/categories",
                categoryBody(name, ctx.categoryIds.get(1)), ctx.adminToken());
    }

    @When("the admin creates a sub-category named {string} under it")
    public void createSubUnderIt(String name) {
        ctx.lastResponse = ApiClient.post("/api/admin/categories",
                categoryBody(name, ctx.categoryId), ctx.adminToken());
    }

    @When("the admin creates a sub-category with a non-existent parent")
    public void createSubWithMissingParent() {
        ctx.lastResponse = ApiClient.post("/api/admin/categories",
                categoryBody(Data.unique("Sub"), Integer.MAX_VALUE), ctx.adminToken());
    }

    @When("the admin deletes that main category")
    public void deleteThatCategory() {
        ctx.lastResponse = ApiClient.delete("/api/admin/categories/" + ctx.categoryId,
                ctx.adminToken());
    }

    @When("the admin requests category id {int}")
    public void getCategory(int id) {
        ctx.lastResponse = ApiClient.get("/api/admin/categories/" + id, ctx.adminToken());
    }

    @When("the admin updates that category to a unique name")
    public void updateThatCategory() {
        ctx.updatedCategoryName = Data.unique("Upd");
        ctx.lastResponse = ApiClient.put("/api/admin/categories/" + ctx.categoryId,
                categoryBody(ctx.updatedCategoryName, null), ctx.adminToken());
    }

    @When("the admin tries to assign that category as its own parent")
    public void assignCategoryAsItsOwnParent() {
        ctx.lastResponse = ApiClient.put("/api/admin/categories/" + ctx.categoryId,
                categoryBody(ctx.categoryName, ctx.categoryId), ctx.adminToken());
    }

    @When("the admin tries to move the first main category under the second")
    public void moveFirstCategoryUnderSecond() {
        ctx.lastResponse = ApiClient.put("/api/admin/categories/" + ctx.categoryId,
                categoryBody(ctx.categoryName, ctx.categoryIds.get(1)), ctx.adminToken());
    }

    @When("the admin requests categories with page zero")
    public void requestCategoriesWithPageZero() {
        ctx.lastResponse = ApiClient.get(
                "/api/admin/categories?page=0&size=10&sortBy=id&sortDir=asc",
                ctx.adminToken());
    }

    @When("the admin requests categories sorted by name descending")
    public void requestCategoriesSortedByNameDescending() {
        ctx.lastResponse = ApiClient.get(
                "/api/admin/categories?search=" + ctx.categorySearchKey
                        + "&page=1&size=100&sortBy=name&sortDir=desc",
                ctx.adminToken());
    }

    @When("the admin requests the dashboard summary")
    public void requestDashboardSummary() {
        ctx.lastResponse = ApiClient.get("/api/admin/dashboard/summary", ctx.adminToken());
    }

    @When("the admin requests the sub-category list")
    public void requestSubCategoryList() {
        ctx.lastResponse = ApiClient.get("/api/admin/categories/sub", ctx.adminToken());
    }

    @Then("the created category has the name that was sent")
    public void createdCategoryHasTheName() {
        assertEquals(ctx.categoryName, ctx.lastResponse.jsonPath().getString("data.name"));
        assertNull(ctx.lastResponse.jsonPath().get("data.parentId"));
    }

    @Then("the trimmed category name is returned")
    public void trimmedCategoryNameIsReturned() {
        assertEquals(ctx.categoryName, ctx.lastResponse.jsonPath().getString("data.name"));
    }

    @Then("the response data field {string} is {string}")
    public void responseDataFieldIs(String field, String value) {
        assertEquals(value, ctx.lastResponse.jsonPath().getString("data." + field));
    }

    @Then("the response data field {string} is the created main category id")
    public void parentIsCreatedMain(String field) {
        assertEquals(ctx.categoryId, ctx.lastResponse.jsonPath().getInt("data." + field));
    }

    @Then("the response parent name is the created main category name")
    public void responseParentNameIsCreatedMainName() {
        assertEquals(ctx.categoryName, ctx.lastResponse.jsonPath().getString("data.parentName"));
    }

    @Then("updated category details are returned")
    public void updatedCategoryDetailsAreReturned() {
        assertEquals(ctx.categoryId, ctx.lastResponse.jsonPath().getInt("data.id"));
        assertEquals(ctx.updatedCategoryName, ctx.lastResponse.jsonPath().getString("data.name"));
        assertNull(ctx.lastResponse.jsonPath().get("data.parentId"));
    }

    @Then("the category remains a main category")
    public void categoryRemainsMainCategory() {
        Response category = ApiClient.get(
                        "/api/admin/categories/" + ctx.categoryId, ctx.adminToken())
                .then().statusCode(200).extract().response();
        assertNull(category.jsonPath().get("data.parentId"),
                "rejected self-parent update must not change the stored category");
    }

    @Then("the category response is sorted by name descending")
    public void categoryResponseIsSortedDescending() {
        List<String> names = ctx.lastResponse.jsonPath()
                .getList("data.content.name", String.class);
        List<String> sorted = new ArrayList<>(names);
        sorted.sort(Comparator.reverseOrder());
        assertEquals(2, names.size(), "only the two seeded categories should match the search");
        assertEquals(sorted, names);
    }

    @Then("the dashboard summary has all required metric fields")
    public void dashboardSummaryHasAllMetricFields() {
        for (String field : List.of(
                "categories.mainCategories", "categories.subCategories",
                "plants.total", "plants.lowStock", "sales.total", "sales.revenue",
                "users.total", "users.active", "users.inactive")) {
            assertNotNull(ctx.lastResponse.jsonPath().get("data." + field), field);
        }
    }

    @Then("the sub-category response contains the created child")
    public void subCategoryResponseContainsCreatedChild() {
        List<Integer> ids = ctx.lastResponse.jsonPath().getList("data.id", Integer.class);
        assertTrue(ids.contains(ctx.categoryIds.get(1)), "sub-category id should be returned");
        List<String> parents = ctx.lastResponse.jsonPath()
                .getList("data.parentName", String.class);
        assertTrue(parents.contains(ctx.categoryName), "parent name should be returned");
    }

    // ------------------------------------------------------------ UI

    @When("the admin opens the Dashboard page")
    public void openDashboard() {
        ctx.page.navigate(Config.BASE_URL + "/admin/dashboard");
    }

    @Then("the dashboard summary cards are visible")
    public void dashboardSummaryCardsAreVisible() {
        Locator body = ctx.page.locator("body");
        for (String label : List.of("Categories", "Plants", "Sales")) {
            assertThat(body).containsText(label);
        }
        assertTrue(body.textContent().contains("Users")
                || body.textContent().contains("Client Users"));
    }

    @Then("the dashboard summary counts match the category data")
    public void dashboardSummaryCountsMatchCategoryData() {
        Response summary = ApiClient.get("/api/admin/dashboard/summary", ctx.adminToken())
                .then().statusCode(200).extract().response();
        Response categories = ApiClient.get(
                        "/api/admin/categories?page=1&size=100&sortBy=id&sortDir=asc",
                        ctx.adminToken())
                .then().statusCode(200).extract().response();
        int mainCategories = summary.jsonPath().getInt("data.categories.mainCategories");
        int subCategories = summary.jsonPath().getInt("data.categories.subCategories");
        assertEquals(mainCategories + subCategories,
                categories.jsonPath().getInt("data.totalElements"),
                "dashboard category counts should match the category list total");
        Locator body = ctx.page.locator("body");
        for (String field : List.of(
                "categories.mainCategories", "categories.subCategories",
                "plants.total", "plants.lowStock", "sales.total", "users.total",
                "users.active", "users.inactive")) {
            String value = summary.jsonPath().getString("data." + field);
            assertMetricDisplayed(body.textContent(), value);
        }
        double revenue = summary.jsonPath().getDouble("data.sales.revenue");
        String amount = String.format(Locale.ROOT, "%.2f", revenue);
        assertMetricDisplayed(body.textContent(), amount);
    }

    @When("the admin clicks View {word} on the Dashboard")
    public void clickDashboardListLink(String label) {
        ctx.page.locator("a:has-text('View " + label + "')").first().click();
    }

    @Then("the admin {word} page is shown")
    public void adminListPageIsShown(String pageName) {
        assertEquals("/admin/" + pageName.toLowerCase(Locale.ROOT),
                URI.create(ctx.page.url()).getPath());
    }

    @When("the admin opens the Add Category page")
    public void openAddCategory() {
        ctx.page.navigate(Config.BASE_URL + "/admin/categories/add");
    }

    @When("the admin opens the Categories page")
    public void openCategories() {
        ctx.page.navigate(Config.BASE_URL + "/admin/categories");
    }

    @When("the admin saves the category with the name {string}")
    public void saveWithName(String name) {
        ctx.page.locator("input[type=text]").first().fill(name);
        ctx.page.locator("button[type=submit]").click();
    }

    @When("the admin saves a new main category with a unique name")
    public void saveWithUniqueName() {
        ctx.categoryName = Data.unique("Cat");
        saveWithName(ctx.categoryName);
    }

    @When("the admin saves a category with the same name")
    public void saveDuplicateName() {
        saveWithName(ctx.categoryName);
    }

    @Then("the category list shows the created category without a parent")
    public void categoryListShowsCreatedMainCategory() {
        assertThat(ctx.page.locator("body"))
                .containsText("Category created successfully");
        searchCategories(ctx.categoryName);
        assertThat(categoryRow(ctx.categoryName)).isVisible();
        Response categories = ApiClient.get(
                        "/api/admin/categories?search=" + ctx.categoryName
                                + "&page=1&size=10&sortBy=id&sortDir=asc",
                        ctx.adminToken())
                .then().statusCode(200).extract().response();
        assertEquals(ctx.categoryName,
                categories.jsonPath().getString("data.content[0].name"));
        assertNull(categories.jsonPath().get("data.content[0].parentId"));
    }

    @When("the admin creates a sub-category with a unique name under that category")
    public void createSubCategoryInUi() {
        ctx.childCategoryName = Data.unique("Sub");
        ctx.page.navigate(Config.BASE_URL + "/admin/categories/add");
        ctx.page.locator("input[type=text]").first().fill(ctx.childCategoryName);
        ctx.page.locator("select").first()
                .selectOption(Integer.toString(ctx.categoryId));
        ctx.page.locator("button[type=submit]").click();
    }

    @Then("the category list shows the sub-category under its parent")
    public void categoryListShowsSubCategoryAndParent() {
        assertThat(ctx.page.locator("body"))
                .containsText("Category created successfully");
        searchCategories(ctx.childCategoryName);
        Locator row = categoryRow(ctx.childCategoryName);
        assertThat(row).isVisible();
        assertThat(row).containsText(ctx.categoryName);
    }

    @Given("main and sub-categories exist for the parent dropdown")
    public void mainAndSubCategoriesExistForDropdown() {
        ctx.categoryName = Data.unique("Main");
        ctx.updatedCategoryName = Data.unique("Main");
        ctx.childCategoryName = Data.unique("Sub");
        ctx.categoryId = ApiClient.createMainCategory(ctx.adminToken(), ctx.categoryName);
        int otherMainId = ApiClient.createMainCategory(ctx.adminToken(), ctx.updatedCategoryName);
        int childId = createSubCategory(ctx.categoryId, ctx.childCategoryName);
        ctx.categoryIds = List.of(ctx.categoryId, otherMainId, childId);
    }

    @When("the admin checks the parent category dropdown on Add and Edit pages")
    public void checkParentDropdownOnAddAndEdit() {
        ctx.page.navigate(Config.BASE_URL + "/admin/categories/add");
        ctx.parentOptionsOnAdd = ctx.page.locator("select").first()
                .locator("option").allTextContents();
        ctx.page.navigate(Config.BASE_URL + "/admin/categories/edit/" + ctx.categoryId);
        ctx.parentOptionsOnEdit = ctx.page.locator("select").first()
                .locator("option").allTextContents();
    }

    @Then("only eligible main categories are offered as parents")
    public void onlyEligibleMainCategoriesAreOffered() {
        assertTrue(ctx.parentOptionsOnAdd.contains(ctx.categoryName));
        assertTrue(ctx.parentOptionsOnAdd.contains(ctx.updatedCategoryName));
        assertFalse(ctx.parentOptionsOnAdd.contains(ctx.childCategoryName));
        assertFalse(ctx.parentOptionsOnEdit.contains(ctx.categoryName));
        assertTrue(ctx.parentOptionsOnEdit.contains(ctx.updatedCategoryName));
        assertFalse(ctx.parentOptionsOnEdit.contains(ctx.childCategoryName));
    }

    @When("the admin edits the created category with a new unique name")
    public void editCreatedCategory() {
        ctx.updatedCategoryName = Data.unique("Edit");
        ctx.page.navigate(Config.BASE_URL + "/admin/categories/edit/" + ctx.categoryId);
        ctx.page.locator("input[type=text]").first().fill(ctx.updatedCategoryName);
        ctx.page.locator("button[type=submit]").click();
    }

    @Then("the category list contains the updated category")
    public void categoryListContainsUpdatedCategory() {
        searchCategories(ctx.updatedCategoryName);
        assertThat(categoryRow(ctx.updatedCategoryName)).isVisible();
        assertFalse(categoryRow(ctx.categoryName).isVisible());
    }

    @When("the admin tries to move that category in the Edit form")
    public void tryMoveMainCategoryInUi() {
        ctx.page.navigate(Config.BASE_URL + "/admin/categories/edit/" + ctx.categoryId);
        ctx.page.locator("select").first()
                .selectOption(Integer.toString(ctx.categoryIds.get(1)));
        ctx.page.locator("button[type=submit]").click();
    }

    @Then("the category move restriction message is shown")
    public void categoryMoveRestrictionMessageIsShown() {
        assertThat(ctx.page.locator("body"))
                .containsText("A category with sub-categories cannot be moved under another category");
    }

    @Given("a sub-category with two plants exists")
    public void subCategoryWithTwoPlantsExists() {
        ctx.categoryName = Data.unique("Main");
        ctx.childCategoryName = Data.unique("Sub");
        int mainId = ApiClient.createMainCategory(ctx.adminToken(), ctx.categoryName);
        ctx.categoryId = createSubCategory(mainId, ctx.childCategoryName);
        createPlantInCategory(ctx.categoryId);
        createPlantInCategory(ctx.categoryId);
        ctx.categoryName = ctx.childCategoryName;
    }

    @Given("a main category with one sub-category and no plants exists")
    public void mainCategoryWithOneSubCategoryExists() {
        mainWithSubExists();
    }

    @When("the admin confirms deletion of that category")
    public void confirmDeleteThatCategory() {
        ctx.page.navigate(Config.BASE_URL + "/admin/categories");
        searchCategories(ctx.categoryName);
        categoryRow(ctx.categoryName).locator("button.btn-delete").click();
        ctx.page.locator(".modal.show").waitFor();
        ctx.page.locator(".modal.show button.btn-danger").click();
    }

    @When("the admin cancels deletion of the created category")
    public void cancelDeleteCreatedCategory() {
        ctx.page.navigate(Config.BASE_URL + "/admin/categories");
        searchCategories(ctx.categoryName);
        categoryRow(ctx.categoryName).locator("button.btn-delete").click();
        ctx.page.locator(".modal.show").waitFor();
        ctx.page.locator(".modal.show button.btn-secondary").click();
    }

    @Then("the category deletion message is {string}")
    public void categoryDeletionMessageIs(String message) {
        assertThat(ctx.page.locator("body")).containsText(message);
    }

    @Then("the category success message disappears automatically")
    public void categorySuccessMessageDisappearsAutomatically() {
        Locator successMessage = ctx.page.locator(".alert:visible")
                .filter(new Locator.FilterOptions()
                        .setHasText("Category deleted successfully"));
        successMessage.waitFor(new Locator.WaitForOptions()
                .setState(com.microsoft.playwright.options.WaitForSelectorState.HIDDEN)
                .setTimeout(7000));
    }

    @When("the admin submits the category search")
    public void submitCategorySearch() {
        ctx.page.locator("button:has-text('Search')").click();
    }

    @Then("no category success message is visible")
    public void noCategorySuccessMessageIsVisible() {
        assertFalse(ctx.page.locator(".alert:visible")
                .filter(new Locator.FilterOptions()
                        .setHasText("Category deleted successfully"))
                .isVisible());
    }

    @Then("the category remains in the list")
    public void categoryRemainsInList() {
        assertThat(categoryRow(ctx.categoryName)).isVisible();
    }

    @Then("the category is no longer in the list")
    public void categoryIsNoLongerInList() {
        assertFalse(categoryRow(ctx.categoryName).isVisible());
    }

    @When("the admin searches categories for the first part of the created name")
    public void searchForFirstPartOfCreatedName() {
        searchCategories(ctx.categoryName.substring(0, ctx.categoryName.length() - 2));
    }

    @When("the admin searches categories for {string}")
    public void searchCategoriesFor(String query) {
        searchCategories(query);
    }

    @Then("the category list contains the created category")
    public void categoryListContainsCreatedCategory() {
        assertThat(categoryRow(ctx.categoryName)).isVisible();
    }

    @Then("the category list shows {string}")
    public void categoryListShowsMessage(String message) {
        assertThat(ctx.page.locator("body")).containsText(message);
    }

    @When("the admin opens category edit URL for id {int}")
    public void openCategoryEditUrl(int id) {
        ctx.page.navigate(Config.BASE_URL + "/admin/categories/edit/" + id);
    }

    @Then("the page shows {string}")
    public void pageShowsText(String text) {
        assertThat(ctx.page.locator("body")).containsText(text);
    }

    @Then("the Users page is shown")
    public void theUsersPageIsShown() {
        assertEquals("/admin/users", URI.create(ctx.page.url()).getPath());
    }

    private Map<String, Object> categoryBody(String name, Integer parentId) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        return body;
    }

    private int createSubCategory(int parentId, String name) {
        return ApiClient.post("/api/admin/categories", categoryBody(name, parentId),
                        ctx.adminToken())
                .then().statusCode(201).extract().path("data.id");
    }

    private void createPlantInCategory(int categoryId) {
        String name = Data.unique("Plant");
        ApiClient.post("/api/admin/plants", Map.of(
                        "name", name, "categoryId", categoryId, "price", 10.0, "quantity", 5),
                ctx.adminToken()).then().statusCode(201);
    }

    private Locator categoryRow(String name) {
        return ctx.page.locator("tr")
                .filter(new Locator.FilterOptions().setHasText(name));
    }

    private void searchCategories(String query) {
        ctx.page.locator(
                "input[type=search], input[name=search], input[placeholder*='Search']")
                .first().fill(query);
        ctx.page.locator("button:has-text('Search')").click();
    }

    private void assertMetricDisplayed(String body, String value) {
        String groupedValue = value.contains(".")
                ? String.format(Locale.ROOT, "%,.2f", Double.parseDouble(value))
                : String.format(Locale.ROOT, "%,d", Long.parseLong(value));
        assertTrue(body.contains(value) || body.contains(groupedValue),
                "dashboard should display metric value " + value);
    }
}
