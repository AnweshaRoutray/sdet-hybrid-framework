package com.framework.tests.api;
import com.framework.api.ApiClient;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
public class ApiClientTest {
    @Test(description = "Fetch products using reusable ApiClient and extract first product ID")
    public void testGetProductsAndSingleProduct() {
        // 1. Fetch product list
        Response listResponse = ApiClient.get("/products");
        Assert.assertEquals(listResponse.statusCode(), 200, "Expected 200 OK for /products");

        String firstProductId = listResponse.jsonPath().getString("data[0].id");
        String firstProductName = listResponse.jsonPath().getString("data[0].name");
        Assert.assertNotNull(firstProductId, "Product ID should not be null");

        System.out.println("Fetched Product: " + firstProductName + " (ID: " + firstProductId + ")");

        // 2. Chain the extracted ID into a second API call
        Response singleResponse = ApiClient.get("/products/" + firstProductId);
        Assert.assertEquals(singleResponse.statusCode(), 200);
        Assert.assertEquals(singleResponse.jsonPath().getString("id"), firstProductId);
    }

    @Test(description = "Verify protected endpoint (/users/me) rejects an invalid Bearer token")
    public void testProtectedEndpointRejectsInvalidToken() {
        Response response = ApiClient.getWithAuth("/users/me", "fake-invalid-token");
        Assert.assertEquals(response.statusCode(), 401, "Expected 401 Unauthorized for invalid token");
    }
}
