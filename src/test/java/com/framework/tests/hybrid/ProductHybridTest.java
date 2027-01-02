package com.framework.tests.hybrid;
import com.framework.api.ApiClient;
import com.framework.api.models.Product;
import com.framework.drivers.DriverFactory;
import com.framework.pages.ProductDetailsPage;
import io.restassured.response.Response;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
public class ProductHybridTest {
    private WebDriver driver;

    @BeforeMethod
    public void setUp() {
        driver = DriverFactory.getDriver();
    }

    @Test(description = "Hybrid Test: Verify UI product name and price match API data")
    public void testUiMatchesApiProductData() {
        // 1. API Layer: Get the first product as our source of truth
        Response listResponse = ApiClient.get("/products");
        Assert.assertEquals(listResponse.statusCode(), 200);
        String firstProductId = listResponse.jsonPath().getString("data[0].id");

        Response singleResponse = ApiClient.get("/products/" + firstProductId);
        Assert.assertEquals(singleResponse.statusCode(), 200);
        Product apiProduct = singleResponse.as(Product.class);

        // 2. UI Layer: Open the exact same product page in Chrome
        ProductDetailsPage productPage = new ProductDetailsPage(driver);
        productPage.open(apiProduct.getId());

        String uiName = productPage.getProductName();
        double uiPrice = productPage.getUnitPrice();

        // 3. Cross-Layer Assertions: UI must match API!
        Assert.assertEquals(uiName, apiProduct.getName(), "UI product name does not match API!");
        Assert.assertEquals(uiPrice, apiProduct.getPrice(), 0.01, "UI product price does not match API!");

        System.out.println("MATCHED -> " + uiName + " | UI: $" + uiPrice + " | API: $" + apiProduct.getPrice());
    }

    @AfterMethod
    public void tearDown() {
        DriverFactory.quitDriver();
    }
}
