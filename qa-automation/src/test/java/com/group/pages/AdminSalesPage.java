package com.group.pages;

import com.group.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Admin App: Sales list page (/admin/sales, SRS 6.5.1). */
public class AdminSalesPage {
    private final Page page;

    public AdminSalesPage(Page page) {
        this.page = page;
    }

    /** Opens the page and waits until the table body has at least one row (a sale or the empty message). */
    public void open() {
        page.navigate(Config.BASE_URL + "/admin/sales");
        rows().first().waitFor();
    }

    public void typeSearch(String text) {
        page.locator("#search").fill(text);
    }

    public void selectCustomerType(String label) {
        page.locator("#customerType").selectOption(label.toUpperCase());
    }

    public void setSoldFrom(String isoDate) {
        page.locator("#soldFrom").fill(isoDate);
    }

    public void setSoldTo(String isoDate) {
        page.locator("#soldTo").fill(isoDate);
    }

    public void pressSearch() {
        page.locator("[data-testid=sale-search-button]").click();
    }

    public Locator headers() {
        return page.locator("#sales-table thead th");
    }

    public Locator soldDateHeader() {
        return page.locator("#sales-table th[data-sort=soldDate]");
    }

    /** Every row of the table body. The empty list shows one row with "No sales found". */
    public Locator rows() {
        return page.locator("#sales-body tr");
    }

    public Locator rowsWithText(String text) {
        return page.locator("#sales-body tr", new Page.LocatorOptions().setHasText(text));
    }

    public Locator customerCells() {
        return page.locator("#sales-body .sale-customer");
    }

    public Locator soldToError() {
        return page.locator("#soldTo-error");
    }

    public Locator deleteDialog() {
        return page.locator(".modal.show");
    }
}
