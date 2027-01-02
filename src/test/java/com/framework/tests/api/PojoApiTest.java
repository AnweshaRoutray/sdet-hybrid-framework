package com.framework.tests.api;
import com.framework.api.ApiClient;
import com.framework.api.models.LoginRequest;
import com.framework.api.models.Product;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
public class PojoApiTest {
    @Test(description = "Deserialize JSON response directly into a Product POJO")
    public void testDeserializeProductPojo() {
        // 1. Get the first product ID from /products
        Response listResponse = ApiClient.get("/products");
        String firstProductId = listResponse.jsonPath().getString("data[0].id");

        // 2. Fetch the single product and map JSON -> Product Java object automatically
        Response singleResponse = ApiClient.get("/products/" + firstProductId);
        Assert.assertEquals(singleResponse.statusCode(), 200);

        Product product = singleResponse.as(Product.class);

        // 3. Assert using type-safe Java getters!
        Assert.assertEquals(product.getId(), firstProductId);
        Assert.assertNotNull(product.getName(), "Product name should not be null");
        Assert.assertTrue(product.getPrice() > 0, "Product price should be greater than 0");

        System.out.println("Product: " + product.getName() + " | Price: $" + product.getPrice());
    }

    @Test(description = "Serialize a LoginRequest POJO into JSON for POST /users/login")
    public void testSerializeLoginRequestPojo() {
        LoginRequest loginPayload = new LoginRequest("wrong@example.com", "WrongPass123!");

        Response response = ApiClient.post("/users/login", loginPayload);
        Assert.assertEquals(response.statusCode(), 401, "Expected 401 Unauthorized for invalid credentials");
    }
}
