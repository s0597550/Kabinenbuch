package de.htw.kabinenbuch.testsupport;

import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;

/**
 * Hilfsfunktionen für Tests: Nutzer registrieren, anmelden und Anfragen mit Login-Cookie senden.
 */
public final class TestUsers {

    public static final String PASSWORD = "geheim1234";
    public static final String COOKIE = "quarkus-credential";

    private TestUsers() {
    }

    /** Registriert einen neuen, eindeutigen Nutzer und liefert sein Login-Cookie. */
    public static String newLoggedInUser() {
        String username = "t_" + UUID.randomUUID().toString().substring(0, 10);
        given()
                .contentType(ContentType.JSON)
                .body(Map.of("username", username, "password", PASSWORD, "displayName", "Coach " + username))
                .when().post("/api/auth/register")
                .then().statusCode(201);
        return given()
                .contentType(ContentType.URLENC)
                .formParam("username", username)
                .formParam("password", PASSWORD)
                .when().post("/api/auth/login")
                .then().statusCode(200)
                .extract().cookie(COOKIE);
    }

    /** Startet eine JSON-Anfrage im Namen des Nutzers mit diesem Cookie. */
    public static RequestSpecification as(String cookie) {
        return given().cookie(COOKIE, cookie).contentType(ContentType.JSON);
    }
}
