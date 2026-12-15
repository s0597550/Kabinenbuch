package de.htw.kabinenbuch.demo;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertFalse;

@QuarkusTest
class DemoDataTest {

    @Inject
    DemoDataLoader loader;

    @Test
    void demoDatenSindOeffentlichSichtbarUndWerdenNurEinmalAngelegt() {
        loader.load();
        // zweiter Aufruf legt nichts doppelt an
        assertFalse(loader.load());

        given().queryParam("q", "Passdreieck mit Abschluss").when().get("/api/discover")
                .then().statusCode(200)
                .body("total", is(1))
                .body("items[0].ownerName", is("Coach Mia"))
                .body("items[0].likeCount", is(2))
                .body("items[0].teaser", startsWith("Drei Gruppen"))
                .body("items[0].diagram.elements.size()", greaterThanOrEqualTo(5));

        // private Demo-Übung bleibt verborgen
        given().queryParam("q", "Laufschule und Kondition").when().get("/api/discover")
                .then().body("total", is(0));

        given().when().get("/api/discover/stats")
                .then().statusCode(200)
                .body("publicExercises", greaterThanOrEqualTo(12))
                .body("coaches", greaterThanOrEqualTo(3));
    }

    @Test
    void demoNutzerKannSichAnmelden() {
        loader.load();
        given().contentType(ContentType.URLENC)
                .formParam("username", DemoDataLoader.DEMO_USER)
                .formParam("password", DemoDataLoader.DEMO_PASSWORD)
                .when().post("/api/auth/login")
                .then().statusCode(200)
                .cookie("quarkus-credential", notNullValue());
    }
}
