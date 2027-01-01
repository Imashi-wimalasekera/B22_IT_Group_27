package com.group.pages;

import com.group.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Admin App: Sell Plant page (/admin/sales/new, SRS 6.5.2). */
public class SellPlantPage {
    private final Page page;

    public SellPlantPage(Page page) {
        this.page = page;
    }

    public void open() {
        page.navigate(Config.BASE_URL + "/admin/sales/new");
    }

    /** The option of one plant in the Plant dropdown. */
    public Locator option(int plantId) {
        return page.locator("#plantId option[value='" + plantId + "']");
    }

    /** Waits until the plant is in the dropdown, then selects it. */
    public void selectPlant(int plantId) {
        page.locator("#plantId").selectOption(String.valueOf(plantId));
    }

    public void enterQuantity(String quantity) {
        page.locator("#quantity").fill(quantity);
    }

    /** "Unit price 20.00 × 2 = Total 40.00", shown once a plant and quantity are entered. */
    public Locator summary() {
        return page.locator("#sale-summary");
    }

    public void sell() {
        page.locator("#sell-button").click();
    }
}
