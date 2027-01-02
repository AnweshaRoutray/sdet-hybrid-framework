package com.framework.pages;
import com.framework.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
public class ProductDetailsPage extends BasePage{
    private final By productName = By.cssSelector("[data-test='product-name']");
    private final By unitPrice = By.cssSelector("[data-test='unit-price']");

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
    }

    public void open(String productId) {
        driver.get(ConfigManager.get("base.url") + "/product/" + productId);
    }

    public String getProductName() {
        return getText(productName);
    }

    public double getUnitPrice() {
        String priceText = getText(unitPrice).replaceAll("[^0-9.]", "");
        return Double.parseDouble(priceText);
    }

}
