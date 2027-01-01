package com.group.api;

import static io.restassured.RestAssured.given;

import com.group.config.Config;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.HashMap;
import java.util.Map;

/** Small RestAssured wrapper. Steps call these methods instead of repeating HTTP code. */
public final class ApiClient {
    private ApiClient() { }

    private static RequestSpecification spec(String token) {
        RequestSpecification s = given().baseUri(Config.BASE_URL).contentType(ContentType.JSON);
        if (token != null) {
            s = s.header("Authorization", "Bearer " + token);
        }
        return s;
    }

    public static Response post(String path, Object body, String token) {
        return spec(token).body(body).post(path);
    }

    public static Response put(String path, Object body, String token) {
        return spec(token).body(body).put(path);
    }

    public static Response get(String path, String token) {
        return spec(token).get(path);
    }

    public static Response get(String path, String token, Map<String, ?> parameters) {
        return spec(token).queryParams(parameters).get(path);
    }

    public static Response patch(String path, String token) {
        return spec(token).patch(path);
    }

    public static Response delete(String path, String token) {
        return spec(token).delete(path);
    }

    // ------------------------------------------------------------------ login

    /** app = "admin" or "client". Returns the raw response (any status). */
    public static Response login(String app, String username, String password) {
        String path;
        if ("admin".equalsIgnoreCase(app)) {
            path = "/api/admin/auth/login";
        } else if ("client".equalsIgnoreCase(app)) {
            path = "/api/client/public/auth/login";
        } else {
            throw new IllegalArgumentException(
                    "Unsupported app: " + app + "; expected 'admin' or 'client'.");
        }
        return post(path, Map.of("username", username, "password", password), null);
    }

    public static String adminToken() {
        return login("admin", Config.ADMIN_USER, Config.ADMIN_PASS)
                .then().statusCode(200).extract().path("data.token");
    }

    public static String clientToken() {
        return login("client", Config.CLIENT_USER, Config.CLIENT_PASS)
                .then().statusCode(200).extract().path("data.token");
    }

    // ------------------------------------------------------------------ test data builders

    public static int createMainCategory(String adminToken, String name) {
        return post("/api/admin/categories", Map.of("name", name), adminToken)
                .then().statusCode(201).extract().path("data.id");
    }

    /** Creates a main category and a sub-category under it. Returns the sub-category id. */
    public static int createSubCategory(String adminToken, String suffix) {
        int mainId = createMainCategory(adminToken, "M" + suffix);
        return post("/api/admin/categories",
                Map.of("name", "S" + suffix, "parentId", mainId), adminToken)
                .then().statusCode(201).extract().path("data.id");
    }

    /** Creates a plant in its own new category. Returns the plant id. */
    public static int createPlant(String adminToken, String name, double price, int quantity) {
        String suffix = name.substring(Math.max(0, name.length() - 6));
        int categoryId = createSubCategory(adminToken, suffix);
        return post("/api/admin/plants",
                Map.of("name", name, "categoryId", categoryId, "price", price,
                        "quantity", quantity),
                adminToken)
                .then().statusCode(201).extract().path("data.id");
    }

    public static int plantStock(String adminToken, int plantId) {
        return get("/api/admin/plants/" + plantId, adminToken)
                .then().statusCode(200).extract().path("data.quantity");
    }

    /** Registers a client through the registration API. extra = additional JSON fields (may be null). */
    public static Response register(String username, String email, String password,
                                    Map<String, Object> extra) {
        Map<String, Object> body = new HashMap<>();
        body.put("fullName", "Auto User");
        body.put("email", email);
        body.put("username", username);
        body.put("password", password);
        body.put("confirmPassword", password);
        if (extra != null) {
            body.putAll(extra);
        }
        return post("/api/client/public/auth/register", body, null);
    }
}
