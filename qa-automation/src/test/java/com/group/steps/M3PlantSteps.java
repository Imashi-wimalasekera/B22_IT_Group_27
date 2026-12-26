package com.group.steps;

import com.group.api.ApiClient;
import com.group.support.Data;
import com.group.support.TestContext;
import io.cucumber.java.en.When;
import java.util.Map;

/** Member 3: Plant Management. The shared step "a plant with price .. and stock .. exists" is in CommonSteps. */
public class M3PlantSteps {
    private final TestContext ctx;

    public M3PlantSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @When("the admin creates a plant with price {double}")
    public void createPlantWithPrice(double price) {
        String suffix = Data.unique("");
        int categoryId = ApiClient.createSubCategory(ctx.adminToken(), suffix);
        ctx.plantName = "Plant" + suffix;
        ctx.lastResponse = ApiClient.post("/api/admin/plants",
                Map.of("name", ctx.plantName, "categoryId", categoryId,
                        "price", price, "quantity", 5),
                ctx.adminToken());
    }
}
