package com.group.steps;

import com.fasterxml.jackson.databind.*;
import com.group.api.ApiClient;
import com.group.support.Data;
import com.group.support.TestContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Tracing;
import io.cucumber.java.*;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class Member3TestData {
    static final String PLANTS = "/api/admin/plants";
    static final String CATEGORIES = "/api/admin/categories";
    static final String SALES = "/api/admin/sales";
    static final ObjectMapper JSON = new ObjectMapper()
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
    final TestContext ctx;
    final Deque<String> owned = new ArrayDeque<>();
    final StringBuilder log = new StringBuilder();
    String id;
    Path dir;
    boolean tracing;
    int before;
    String candidate;

    public Member3TestData(TestContext ctx) {
        this.ctx = ctx;
    }

    @Before("@member3_224009N")
    public void begin(Scenario scenario) throws Exception {
        id = scenario.getSourceTagNames().stream().filter(t -> t.startsWith("@M3-"))
                .findFirst().orElseThrow().substring(1);
        dir = Files.createDirectories(Path.of("target", "member3"));
    }

    void trace() {
        ctx.browserContext.tracing().start(new Tracing.StartOptions()
                .setScreenshots(true).setSnapshots(false).setSources(false));
        tracing = true;
    }

    JsonNode call(String method, String path, Object body) {
        try {
            String payload = body == null ? "" : JSON.writeValueAsString(body);
            String token = ctx.adminToken();
            ctx.lastResponse = switch (method) {
                case "GET" -> ApiClient.get(path, token);
                case "POST" -> ApiClient.post(path, payload, token);
                case "PUT" -> ApiClient.put(path, payload, token);
                case "DELETE" -> ApiClient.delete(path, token);
                default -> throw new IllegalArgumentException(method);
            };
            int status = ctx.lastResponse.statusCode();
            JsonNode result = JSON.readTree(ctx.lastResponse.asString());
            log.append(method + " " + path + " " + payload + "\n" + status + " " + result + "\n");
            if (method.equals("POST") && status == 201) {
                int key = result.path("data").path("id").asInt();
                assertTrue(key > 0, "Missing created ID");
                owned.push(path + "/" + key);
            }
            return result;
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }

    JsonNode get(String path) {
        var previous = ctx.lastResponse;
        JsonNode result = call("GET", path, null);
        assertEquals(200, ctx.lastResponse.statusCode(), path);
        assertEquals(JSON.valueToTree(true), result.get("success"));
        ctx.lastResponse = previous;
        return result.required("data");
    }

    int create(String path, Object body) {
        var result = call("POST", path, body);
        assertEquals(201, ctx.lastResponse.statusCode(), result.toString());
        return result.required("data").required("id").asInt();
    }

    int category(String name, int parent) {
        for (var c : get(CATEGORIES + (parent == 0 ? "/main" : "/sub"))) {
            if (name.equalsIgnoreCase(c.path("name").asText())) {
                assertEquals(parent, c.path("parentId").asInt(), "Existing category parent");
                return c.required("id").asInt();
            }
        }
        return create(CATEGORIES, parent == 0 ? Map.of("name", name)
                : Map.of("name", name, "parentId", parent));
    }

    JsonNode search(String name) {
        return get(PLANTS + "?size=100&search=" + name);
    }

    String available(String name) {
        for (var p : search(name).required("content")) {
            if (name.equalsIgnoreCase(p.path("name").asText())) return Data.unique(name + " ");
        }
        return name;
    }

    void baseline(String name) {
        candidate = name;
        before = search(name).required("totalElements").asInt();
    }

    @After(value = "@member3_224009N", order = 20000)
    public void finish(Scenario scenario) throws Exception {
        try {
            if (ctx.page != null) {
                ctx.page.screenshot(new Page.ScreenshotOptions().setFullPage(true)
                        .setPath(dir.resolve(id + ".png")));
                if (tracing) {
                    var options = new Tracing.StopOptions();
                    if (scenario.isFailed()) options.setPath(dir.resolve(id + ".zip"));
                    ctx.browserContext.tracing().stop(options);
                }
            }
        } finally {
            List<String> failed = new ArrayList<>();
            for (String path : owned) {
                try {
                    call("DELETE", path, null);
                    if (!List.of(200, 204, 404).contains(ctx.lastResponse.statusCode())) failed.add(path);
                } catch (RuntimeException e) {
                    failed.add(path);
                }
            }
            Files.writeString(dir.resolve(id + ".txt"), log);
            assertTrue(failed.isEmpty(), "Cleanup failed " + failed);
        }
    }
}
