package de.htw.kabinenbuch.user;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@QuarkusTest
class AuthResourceTest {

    private static final String PASSWORD = "geheim1234";

    /** Jeder Test nutzt einen eigenen Benutzernamen, damit sich Tests nicht stören. */
    private static String uniqueName() {
        return "trainer_" + UUID.randomUUID().toString().substring(0, 8);
    }

    private static void register(String username) {
        given()
                .contentType(ContentType.JSON)
                .body(Map.of("username", username, "password", PASSWORD, "displayName", "Coach Test"))
                .when().post("/api/auth/register")
                .then()
                .statusCode(201);
    }

    private static Response login(String username, String password) {
        return given()
                .contentType(ContentType.URLENC)
                .formParam("username", username)
                .formParam("password", password)
                .when().post("/api/auth/login");
    }

    @Test
    void registrierenLiefert201OhnePasswort() {
        String name = uniqueName();
        given()
                .contentType(ContentType.JSON)
                .body(Map.of("username", name, "password", PASSWORD, "displayName", "Batu"))
                .when().post("/api/auth/register")
                .then()
                .statusCode(201)
                .body("username", is(name))
                .body("displayName", is("Batu"))
                .body("id", notNullValue())
                .body("passwordHash", nullValue())
                .body("password", nullValue());
    }

    @Test
    void doppelterBenutzernameLiefert409() {
        String name = uniqueName();
        register(name);
        given()
                .contentType(ContentType.JSON)
                .body(Map.of("username", name.toUpperCase(), "password", PASSWORD, "displayName", "Kopie"))
                .when().post("/api/auth/register")
                .then()
                .statusCode(409)
                .body("message", is("Benutzername ist bereits vergeben"));
    }

    @Test
    void zuKurzesPasswortLiefert400() {
        given()
                .contentType(ContentType.JSON)
                .body(Map.of("username", uniqueName(), "password", "kurz", "displayName", "Test"))
                .when().post("/api/auth/register")
                .then()
                .statusCode(400)
                .body("violations.message", hasItem("Passwort muss mindestens 8 Zeichen lang sein"));
    }

    @Test
    void ungueltigerBenutzernameLiefert400() {
        given()
                .contentType(ContentType.JSON)
                .body(Map.of("username", "mit leerzeichen", "password", PASSWORD, "displayName", "Test"))
                .when().post("/api/auth/register")
                .then()
                .statusCode(400);
    }

    @Test
    void loginMitRichtigemPasswortSetztCookie() {
        String name = uniqueName();
        register(name);
        Response response = login(name, PASSWORD);
        response.then().statusCode(200);
        assertNotNull(response.getCookie("quarkus-credential"));
    }

    @Test
    void loginMitFalschemPasswortLiefert401() {
        String name = uniqueName();
        register(name);
        login(name, "falsches-passwort").then().statusCode(401);
    }

    @Test
    void meOhneAnmeldungLiefert401() {
        given()
                .when().get("/api/auth/me")
                .then()
                .statusCode(401);
    }

    @Test
    void meMitCookieLiefertEigenenNutzer() {
        String name = uniqueName();
        register(name);
        String cookie = login(name, PASSWORD).getCookie("quarkus-credential");
        given()
                .cookie("quarkus-credential", cookie)
                .when().get("/api/auth/me")
                .then()
                .statusCode(200)
                .body("username", is(name))
                .body("displayName", is("Coach Test"));
    }

    @Test
    void logoutLoeschtCookie() {
        given()
                .when().post("/api/auth/logout")
                .then()
                .statusCode(204)
                .cookie("quarkus-credential", "");
    }
}
