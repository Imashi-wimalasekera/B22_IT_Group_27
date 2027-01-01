package com.group.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static com.group.steps.Member3TestData.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.group.config.Config;
import com.group.support.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** Member 3: Plant Management API and UI. */
public class M3PlantSteps {
    private final TestContext ctx;

    private final Member3TestData data;
    private JsonNode response;

    public M3PlantSteps(TestContext ctx, Member3TestData data) {
        this.ctx = ctx;
        this.data = data;
    }

    @Given("the admin plant categories exist")
    public void theAdminPlantCategoriesExist() {
        ctx.mainCategoryName = "M3Indoor";
        ctx.subCategoryName = "M3Ferns";
        ctx.secondSubCategoryName = "M3Cacti";
        ctx.mainCategoryId = data.category(ctx.mainCategoryName, 0);
        ctx.subCategoryId = data.category(ctx.subCategoryName, ctx.mainCategoryId);
        ctx.secondSubCategoryId = data.category(ctx.secondSubCategoryName, ctx.mainCategoryId);
    }

    private int createPlant(String name, int categoryId, double price, int quantity) {
        return data.create(PLANTS, Map.of("name", name, "categoryId", categoryId,
                "price", BigDecimal.valueOf(price), "quantity", quantity));
    }

    @Then("the plant success flag is {word}")
    public void success(String value) {
        assertEquals(JSON.valueToTree(Boolean.parseBoolean(value)), response.get("success"));
    }

    @Then("no additional plant was saved")
    public void unchanged() {
        assertEquals(data.before, data.search(data.candidate).required("totalElements").asInt());
        if (ctx.page != null) assertThat(ctx.page).hasURL(Config.BASE_URL + "/admin/plants/add");
        else if (!data.id.endsWith("005")) assertEquals(1, response.required("errors").size());
    }

    @When("the admin creates a plant with the workbook name, price {double}, and quantity {int}")
    public void createPlantWithValidDetails(double price, int quantity) {
        ctx.plantName = data.available("M3 Snake Plant");
        ctx.expectedPlantPrice = price;
        ctx.expectedPlantQuantity = quantity;
        plantRequest(ctx.plantName, ctx.subCategoryId, price, quantity);
    }

    @When("the admin creates a plant with a trailing-zero price")
    public void createPlantWithTrailingZeroPrice() {
        ctx.plantName = data.available("M3 Trailing Zero");
        ctx.expectedPlantPrice = 10.5;
        ctx.expectedPlantQuantity = 3;
        plantRequest(ctx.plantName, ctx.subCategoryId,
                new BigDecimal("10.500"), 3);
    }

    @When("the admin creates a plant with price {double}")
    public void createPlantWithPrice(double price) {
        ctx.plantName = data.available(price == 0 ? "M3 Zero Price" : price < 0 ? "M3 Order Test" : "M3 Too Costly");
        plantRequest(ctx.plantName, ctx.subCategoryId, price, 5);
    }

    private void plantRequest(String name, int categoryId, Object price, int quantity) {
        data.baseline(name);
        response = data.call("POST", PLANTS, Map.of("name", name, "categoryId", categoryId,
                "price", price, "quantity", quantity));
        if (ctx.lastResponse.statusCode() == 201 && !List.of("M3-API-001", "M3-API-002").contains(data.id)) {
            // Preserve evidence of unexpected persistence before the status assertion fails.
            data.search(name);
        }
    }

    @When("the admin creates a plant with an empty request body")
    public void createPlantWithEmptyBody() {
        data.baseline("");
        response = data.call("POST", PLANTS, Map.of());
    }

    @When("the admin creates a plant with a text price and a short name")
    public void createPlantWithTextPriceAndShortName() {
        plantRequest("Ab", ctx.subCategoryId, "abc", 5);
    }

    @When("the admin creates a plant under the main category")
    public void createPlantUnderMainCategory() {
        plantRequest(data.available("M3 Main Cat Plant"), ctx.mainCategoryId, 10.0, 5);
    }

    @Given("a plant exists for the duplicate name check")
    public void aPlantExistsForDuplicateNameCheck() {
        boolean ui = ctx.page != null;
        ctx.plantName = data.available(ui ? "M3 Aloe Vera" : "M3 Snake Plant");
        ctx.plantId = createPlant(ctx.plantName, ui ? ctx.secondSubCategoryId : ctx.subCategoryId, 25, 10);
    }

    @When("the admin creates a plant using the same name in upper case")
    public void createPlantUsingNameInUpperCase() {
        plantRequest(ctx.plantName.toUpperCase(), ctx.subCategoryId, 15.0, 2);
    }

    @When("the admin updates that plant with valid details")
    public void updatePlantWithValidDetails() {
        ctx.secondPlantName = data.available("M3 Rubber Tree");
        response = data.call("PUT", PLANTS + "/" + ctx.plantId,
                Map.of("name", ctx.secondPlantName, "categoryId", ctx.subCategoryId,
                        "price", 15.0, "quantity", 8));
    }

    @Then("the plant response contains the submitted plant details")
    public void plantResponseContainsSubmittedDetails() {
        JsonNode plant = response.required("data");
        int id = plant.required("id").asInt();
        details(plant, ctx.plantName, ctx.expectedPlantPrice, ctx.expectedPlantQuantity);
        details(data.get(PLANTS + "/" + id), ctx.plantName, ctx.expectedPlantPrice, ctx.expectedPlantQuantity);
    }

    private void details(JsonNode plant, String name, double price, int quantity) {
        assertEquals(name, plant.required("name").asText());
        assertEquals(ctx.subCategoryName, plant.required("categoryName").asText());
        assertEquals(ctx.mainCategoryName, plant.required("parentCategoryName").asText());
        assertEquals(quantity, plant.required("quantity").intValue());
        assertEquals(0, BigDecimal.valueOf(price).compareTo(plant.required("price").decimalValue()));
        assertEquals(JSON.valueToTree(quantity < 5), plant.get("lowStock"));
    }

    @Then("the plant response has all required field errors")
    public void plantResponseHasAllRequiredFieldErrors() {
        assertEquals("Plant name is required", ctx.lastResponse.jsonPath().getString("errors.name"));
        assertEquals("Category is required",
                ctx.lastResponse.jsonPath().getString("errors.categoryId"));
        assertEquals("Price is required", ctx.lastResponse.jsonPath().getString("errors.price"));
        assertEquals("Quantity is required",
                ctx.lastResponse.jsonPath().getString("errors.quantity"));
    }

    @Then("the response does not contain a name error")
    public void responseDoesNotContainNameError() {
        assertNull(ctx.lastResponse.jsonPath().getString("errors.name"));
    }

    @Given("a plant exists for the update check")
    public void aPlantExistsForUpdateCheck() {
        boolean ui = ctx.page != null;
        ctx.plantName = data.available(ui ? "M3 Aloe Vera" : "M3 Update Me");
        ctx.plantId = createPlant(ctx.plantName, ui ? ctx.secondSubCategoryId : ctx.subCategoryId, 25, 10);
    }

    @Then("the updated plant details can be retrieved")
    public void updatedPlantDetailsCanBeRetrieved() {
        details(data.get(PLANTS + "/" + ctx.plantId), ctx.secondPlantName, 15, 8);
        details(response.required("data"), ctx.secondPlantName, 15, 8);
    }

    @Given("an unsold plant exists for deletion")
    public void anUnsoldPlantExistsForDeletion() {
        ctx.plantName = data.available("M3 Delete Me");
        ctx.plantId = createPlant(ctx.plantName, ctx.subCategoryId, 20.0, 10);
    }

    @Given("a plant with a sale exists for deletion")
    public void aPlantWithSaleExistsForDeletion() {
        ctx.plantName = data.available("M3 Sold Plant");
        ctx.plantId = createPlant(ctx.plantName, ctx.subCategoryId, 20.0, 10);
        data.create(SALES, Map.of("plantId", ctx.plantId, "quantity", 1));
    }

    @When("the admin deletes that plant")
    public void deleteThatPlant() {
        response = data.call("DELETE", PLANTS + "/" + ctx.plantId, null);
    }

    @Then("the deleted plant is not found")
    public void deletedPlantIsNotFound() {
        String path = PLANTS + "/" + ctx.plantId;
        JsonNode missing = data.call("GET", path, null);
        assertEquals(404, ctx.lastResponse.statusCode());
        assertEquals("Plant not found", missing.required("message").asText());
        assertEquals(JSON.valueToTree(false), missing.get("success"));
        assertFalse(response.has("data"));
    }

    @Then("the plant still exists")
    public void plantStillExists() {
        assertEquals(ctx.plantName, data.get(PLANTS + "/" + ctx.plantId).required("name").asText());
    }

    @When("the admin requests plants with page size {int}")
    public void requestPlantsWithPageSize(int size) {
        response = data.call("GET", PLANTS + "?size=" + size, null);
    }

    @Given("a plant exists for the search check")
    public void aPlantExistsForSearchCheck() {
        ctx.plantName = data.available("M3 Snake Plant");
        createPlant(ctx.plantName, ctx.subCategoryId, 12.5, 10);
        createPlant(data.available("M3 Aloe Vera"), ctx.secondSubCategoryId, 25, 10);
    }

    @When("the admin searches plants using a lower-case partial name")
    public void searchPlantsUsingLowerCasePartialName() {
        response = data.call("GET", PLANTS + "?search=snake", null);
    }

    @Then("the plant search returns only matching plants")
    public void matchingPlants() {
        List<String> names = ctx.lastResponse.jsonPath().getList("data.content.name");
        assertTrue(names.contains(ctx.plantName), names.toString());
        assertTrue(names.stream().allMatch(name -> name.toLowerCase().contains("snake")));
    }

    @Given("plants exist in both admin plant sub-categories")
    public void plantsExistInBothSubCategories() {
        ctx.plantName = data.available("M3 Fiddle Leaf");
        ctx.secondPlantName = data.available("M3 Aloe Vera");
        ctx.plantId = createPlant(ctx.plantName, ctx.subCategoryId, 12.5, 10);
        createPlant(ctx.secondPlantName, ctx.secondSubCategoryId, 25.0, 10);
    }

    @When("the admin filters plants by the main category")
    public void filterPlantsByMainCategory() {
        response = data.call("GET", PLANTS + "?categoryId=" + ctx.mainCategoryId, null);
    }

    @Then("the plant listing contains both sub-category plants")
    public void plantListingContainsBothSubCategoryPlants() {
        List<String> names = ctx.lastResponse.jsonPath().getList("data.content.name");
        assertTrue(names.contains(ctx.plantName));
        assertTrue(names.contains(ctx.secondPlantName));
        for (var plant : response.required("data").required("content")) {
            String name = plant.required("name").asText();
            if (name.equals(ctx.plantName)) assertEquals(ctx.subCategoryName, plant.required("categoryName").asText());
            if (name.equals(ctx.secondPlantName)) assertEquals(ctx.secondSubCategoryName, plant.required("categoryName").asText());
        }
        List<String> parentNames =
                ctx.lastResponse.jsonPath().getList("data.content.parentCategoryName");
        assertTrue(parentNames.stream().allMatch(ctx.mainCategoryName::equals));
    }

}
