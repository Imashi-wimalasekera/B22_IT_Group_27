package com.group.pages;

import com.group.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class ClientLoginPage {
    private final Page page;

    public ClientLoginPage(Page page) {
        this.page = page;
    }

    public void open() {
        page.navigate(Config.BASE_URL + "/client/login");
    }

    public void login(String username, String password) {
        page.locator("#username").fill(username);
        page.locator("#password").fill(password);
        page.locator("button[type=submit]").click();
    }

    public Locator message() {
        return page.locator(".alert:visible").first();
    }
}
