package com.framework.tests.api;
import com.framework.config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
public class BasicApiTest {
    @BeforeClass
    public void setUp() {
        // Points REST Assured to https://api.practicesoftwaretesting.com from config.properties
        RestAssured.baseURI = ConfigManager.get("api.base.url");
    }

    @Test(description = "GET request: Fetch list of products and verify status & structure")
    public void testGetProducts() {
        given()
                .log().uri() // Prints the request URL in the console so you can see what was called
                .when()
                .get("/products")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("data", not(empty()))                 // Verifies the products list is not empty
                .body("data[0].id", notNullValue())         // Checks the first product has an ID
                .body("data[0].name", notNullValue());      // Checks the first product has a name
    }

    @Test(description = "POST request: Send invalid login and verify 401 Unauthorized")
    public void testInvalidLoginReturns401() {
        String requestBody = """
                {
                    "email": "wrong@example.com",
                    "password": "WrongPassword123!"
                }
                """;

        given()
                .contentType(ContentType.JSON)
                .body(requestBody)
                .when()
                .post("/users/login")
                .then()
                .log().ifValidationFails()
                .statusCode(401)
                .body("error", containsStringIgnoringCase("unauthorized"));
    }
}
