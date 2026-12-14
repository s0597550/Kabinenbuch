package de.htw.kabinenbuch.library;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static de.htw.kabinenbuch.testsupport.TestUsers.as;
import static de.htw.kabinenbuch.testsupport.TestUsers.newLoggedInUser;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
public class FolderResourceTest {

    public static long createFolder(String cookie, String name) {
        return as(cookie)
                .body(Map.of("name", name, "description", "Testordner"))
                .when().post("/api/folders")
                .then().statusCode(201)
                .extract().jsonPath().getLong("id");
    }

    @Test
    void ordnerAnlegenUndAuflisten() {
        String cookie = newLoggedInUser();
        as(cookie)
                .body(Map.of("name", "  Passspiel  ", "description", "Alles rund ums Passen"))
                .when().post("/api/folders")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("name", is("Passspiel"))
                .body("visibility", is("PRIVATE"))
                .body("exerciseCount", is(0));
        createFolder(cookie, "Aufwärmen");

        as(cookie)
                .when().get("/api/folders")
                .then()
                .statusCode(200)
                .body("name", contains("Aufwärmen", "Passspiel"));
    }

    @Test
    void ohneAnmeldungKeinZugriff() {
        given().when().get("/api/folders").then().statusCode(401);
    }

    @Test
    void leererNameLiefert400() {
        as(newLoggedInUser())
                .body(Map.of("name", "   "))
                .when().post("/api/folders")
                .then()
                .statusCode(400)
                .body("violations.message", hasItem("Ordnername fehlt"));
    }

    @Test
    void doppelterNameLiefert409() {
        String cookie = newLoggedInUser();
        createFolder(cookie, "Torabschluss");
        as(cookie)
                .body(Map.of("name", "torabschluss"))
                .when().post("/api/folders")
                .then()
                .statusCode(409);
    }

    @Test
    void gleicherNameBeiVerschiedenenNutzernIstErlaubt() {
        createFolder(newLoggedInUser(), "Pressing");
        createFolder(newLoggedInUser(), "Pressing");
    }

    @Test
    void ordnerUmbenennen() {
        String cookie = newLoggedInUser();
        long id = createFolder(cookie, "Alt");
        as(cookie)
                .body(Map.of("name", "Neu", "description", "geändert"))
                .when().put("/api/folders/" + id)
                .then()
                .statusCode(200)
                .body("name", is("Neu"))
                .body("description", is("geändert"));
    }

    @Test
    void fremdeOrdnerSindUnsichtbar() {
        String owner = newLoggedInUser();
        String stranger = newLoggedInUser();
        long id = createFolder(owner, "Geheim");

        as(stranger).when().get("/api/folders/" + id).then().statusCode(404);
        as(stranger).body(Map.of("name", "Gehackt")).when().put("/api/folders/" + id).then().statusCode(404);
        as(stranger).when().delete("/api/folders/" + id).then().statusCode(404);
        as(stranger).when().get("/api/folders").then().statusCode(200).body("$", hasSize(0));

        as(owner).when().get("/api/folders/" + id).then().statusCode(200).body("name", is("Geheim"));
    }

    @Test
    void ordnerLoeschenLoeschtAuchSeineUebungen() {
        String cookie = newLoggedInUser();
        long folderId = createFolder(cookie, "Wegwerfen");
        long exerciseId = ExerciseResourceTest.createExercise(cookie, folderId, "Rondo 4 gegen 2");

        as(cookie).when().delete("/api/folders/" + folderId).then().statusCode(204);
        as(cookie).when().get("/api/folders/" + folderId).then().statusCode(404);
        as(cookie).when().get("/api/exercises/" + exerciseId).then().statusCode(404);
    }
}
