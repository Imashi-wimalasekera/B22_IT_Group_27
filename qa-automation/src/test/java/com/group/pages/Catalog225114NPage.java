package com.group.pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.group.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.BoundingBox;
import com.microsoft.playwright.options.SelectOption;

public class Catalog225114NPage {
    private final Page page;
    private final Locator grid;

    public Catalog225114NPage(Page page) {
        this.page = page;
        grid = page.getByTestId("plant-grid");
    }

    public void open() {
        page.navigate(Config.BASE_URL + "/client/plants");
        assertThat(page.getByRole(AriaRole.HEADING,
                new Page.GetByRoleOptions().setName("Plant Catalog").setExact(true))).isVisible();
        // Wait for the initial GET to render before interacting with the filters.
        assertThat(cards().first().or(empty()).or(grid.getByText("Plants could not be loaded."))).isVisible();
    }

    public void search(String search) {
        page.getByTestId("catalog-search").fill(search);
        page.getByTestId("catalog-search-button").click();
    }

    public void filter(long categoryId) {
        page.getByTestId("catalog-category-filter").selectOption(Long.toString(categoryId));
    }

    public void sort(String label) {
        page.getByTestId("catalog-sort").selectOption(new SelectOption().setLabel(label));
    }

    public Locator pageButton(int number) {
        return page.getByTestId("pagination").getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Page " + number).setExact(true));
    }

    public Locator empty() {
        return grid.getByTestId("catalog-empty");
    }

    public Locator cards() {
        return grid.locator(".plant-card");
    }

    public Locator names() {
        return cards().locator(".plant-name");
    }

    public Locator prices() {
        return cards().locator(".plant-price");
    }

    public Locator card(String name) {
        return cards().filter(new Locator.FilterOptions().setHas(page.getByRole(AriaRole.LINK,
                new Page.GetByRoleOptions().setName(name).setExact(true))));
    }

    public Locator buy(String name) {
        return card(name).getByRole(AriaRole.BUTTON,
                new Locator.GetByRoleOptions().setName("Buy " + name).setExact(true));
    }

    public void tryBuy(String name) {
        Locator button = buy(name);
        assertThat(button).isVisible();
        button.scrollIntoViewIfNeeded();
        // A real pointer attempt also works on a native disabled button.
        BoundingBox box = button.boundingBox();
        page.mouse().click(box.x + box.width / 2, box.y + box.height / 2);
    }
}
