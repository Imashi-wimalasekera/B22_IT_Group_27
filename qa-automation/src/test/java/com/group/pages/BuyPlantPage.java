package com.group.pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.group.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** Client App: Buy Plant page (/client/plants/{id}/buy, SRS 7.5). */
public class BuyPlantPage {
    private final Page page;

    public BuyPlantPage(Page page) {
        this.page = page;
    }

    /** Opens the page and waits until the plant details are loaded. */
    public void open(int plantId, String plantName) {
        page.navigate(Config.BASE_URL + "/client/plants/" + plantId + "/buy");
        assertThat(page.locator("#plant-name")).hasText(plantName);
    }

    public void enterQuantity(String quantity) {
        page.locator("#quantity").fill(quantity);
    }

    public void confirm() {
        page.locator("#confirm-purchase").click();
    }

    public Locator confirmButton() {
        return page.locator("#confirm-purchase");
    }

    public Locator totalPrice() {
        return page.locator("#total-price");
    }

    public Locator availableStock() {
        return page.locator("#available-stock");
    }

    public Locator outOfStockMessage() {
        return page.locator("#out-of-stock");
    }
}
