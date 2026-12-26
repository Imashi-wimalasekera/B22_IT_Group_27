package com.group.pages;

import com.group.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class AdminUsersPage {
    private final Page page;

    public AdminUsersPage(Page page) {
        this.page = page;
    }

    /** Opens the Users list already filtered by the username (search is kept in the URL). */
    public void openFor(String username) {
        page.navigate(Config.BASE_URL + "/admin/users?search=" + username);
    }

    public Locator row(String username) {
        return page.locator("tbody tr", new Page.LocatorOptions().setHasText(username));
    }

    public void clickDeactivate(String username) {
        row(username).getByText("Deactivate").click();
    }

    public void confirmInDialog() {
        page.locator(".modal.show button:has-text('Deactivate')").click();
    }

    public void cancelInDialog() {
        page.locator(".modal.show button:has-text('Cancel')").click();
    }

    public Locator statusBadge(String username) {
        return row(username).locator(".badge");
    }
}
