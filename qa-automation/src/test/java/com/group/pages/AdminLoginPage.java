package com.group.pages;

import com.group.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class AdminLoginPage {
    private final Page page;

    public AdminLoginPage(Page page) {
        this.page = page;
    }

    public void open() {
        page.navigate(Config.BASE_URL + "/admin/login");
    }

    public void login(String username, String password) {
        page.locator("input[type=text]").fill(username);
        page.locator("input[type=password]").fill(password);
        page.locator("button[type=submit]").click();
    }

    /** The red or green message box at the top of the card. */
    public Locator message() {
        return page.locator(".alert:visible").first();
    }
}
