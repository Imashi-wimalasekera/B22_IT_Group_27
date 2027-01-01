package com.group.support;

import com.group.api.ApiClient;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import io.restassured.response.Response;
import java.util.ArrayList;
import java.util.List;

/**
 * Data shared by all step classes during ONE scenario.
 * PicoContainer creates a new TestContext for every scenario and gives the same
 * object to every class that asks for it in its constructor.
 */
public class TestContext {
    // --- UI (filled by Hooks for scenarios tagged @ui) ---
    public Playwright playwright;
    public Browser browser;
    public BrowserContext browserContext;
    public Page page;

    // --- API ---
    public Response lastResponse;

    // --- values created by Given steps ---
    public String plantName;
    public int plantId;
    public String categoryName;
    public String categorySearchKey;
    public String updatedCategoryName;
    public String childCategoryName;
    public int categoryId;
    public List<Integer> categoryIds;
    public List<String> parentOptionsOnAdd;
    public List<String> parentOptionsOnEdit;
    public String mainCategoryName;
    public int mainCategoryId;
    public String subCategoryName;
    public int subCategoryId;
    public String secondSubCategoryName;
    public int secondSubCategoryId;
    public String secondPlantName;
    public String searchTerm;
    public double expectedPlantPrice;
    public int expectedPlantQuantity;
    public List<String> paginationPlantNames = new ArrayList<>();
    public List<String> expectedPaginationPlantNames = new ArrayList<>();
    public String username;
    public String otherUsername;
    public String password;
    public int userId;
    public int adminId;
    public String clientTokenBefore;

    private String adminToken;
    private String clientToken;

    /** Logs in as admin the first time it is needed, then reuses the token. */
    public String adminToken() {
        if (adminToken == null) {
            adminToken = ApiClient.adminToken();
        }
        return adminToken;
    }

    public String clientToken() {
        if (clientToken == null) {
            clientToken = ApiClient.clientToken();
        }
        return clientToken;
    }
}
