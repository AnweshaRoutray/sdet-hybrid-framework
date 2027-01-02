package com.framework.api;
import com.framework.config.ConfigManager;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;
public class ApiClient {
    // Base request setup shared by ALL API calls (no more repeating baseURI or Content-Type)
    public static RequestSpecification getBaseSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(ConfigManager.get("api.base.url"))
//                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .log(LogDetail.URI) // Prints the URL in the console for easy debugging
                .build();
    }

    // Overloaded spec that automatically attaches a JWT Bearer token for protected endpoints
    public static RequestSpecification getAuthSpec(String token) {
        return new RequestSpecBuilder()
                .addRequestSpecification(getBaseSpec())
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }

    // Reusable GET request helper
    public static Response get(String endpoint) {
        return given()
                .spec(getBaseSpec())
                .when()
                .get(endpoint)
                .then()
                .extract()
                .response();
    }

    // Reusable authenticated GET request helper
    public static Response getWithAuth(String endpoint, String token) {
        return given()
                .spec(getAuthSpec(token))
                .when()
                .get(endpoint)
                .then()
                .extract()
                .response();
    }

    // Reusable POST request helper
    public static Response post(String endpoint, Object body) {
        return given()
                .spec(getBaseSpec())
                .body(body)
                .when()
                .post(endpoint)
                .then()
                .extract()
                .response();
    }

    // Logs in via API and extracts the JWT access_token
    public static String getAuthToken(String email, String password) {
        String loginBody = """
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(email, password);

        Response response = post("/users/login", loginBody);
        return response.jsonPath().getString("access_token");
    }
}
