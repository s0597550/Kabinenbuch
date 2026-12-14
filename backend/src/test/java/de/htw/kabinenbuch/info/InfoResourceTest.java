package de.htw.kabinenbuch.info;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

@QuarkusTest
class InfoResourceTest {

    @Test
    void infoLiefertNameUndStatus() {
        given()
                .when().get("/api/info")
                .then()
                .statusCode(200)
                .body("name", is("Kabinenbuch"))
                .body("status", is("ok"));
    }

    @Test
    void healthCheckIstOk() {
        given()
                .when().get("/q/health/ready")
                .then()
                .statusCode(200)
                .body("status", is("UP"));
    }
}
