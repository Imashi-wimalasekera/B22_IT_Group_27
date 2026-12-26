package com.group.steps;

import com.group.api.ApiClient;
import com.group.support.TestContext;
import io.cucumber.java.en.When;
import java.util.Map;

/** Member 4: Sales and Buy Plant. */
public class M4SalesSteps {
    private final TestContext ctx;

    public M4SalesSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @When("the admin sells {int} of the plant")
    public void theAdminSells(int quantity) {
        ctx.lastResponse = ApiClient.post("/api/admin/sales",
                Map.of("plantId", ctx.plantId, "quantity", quantity), ctx.adminToken());
    }

    @When("the client buys {int} of the plant")
    public void theClientBuys(int quantity) {
        ctx.lastResponse = ApiClient.post("/api/client/purchases",
                Map.of("plantId", ctx.plantId, "quantity", quantity), ctx.clientToken());
    }
}
