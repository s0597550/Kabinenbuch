package de.htw.kabinenbuch.library;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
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
public class ExerciseResourceTest {

    /** Gültige Beispiel-Übung: Passdreieck für 10–14 Spieler mit einer Variante für 8–9. */
    public static Map<String, Object> exerciseBody(long folderId, String title) {
        Map<String, Object> body = new HashMap<>();
        body.put("folderId", folderId);
        body.put("title", title);
        body.put("description", "Drei Gruppen passen im Dreieck und schließen auf das Minitor ab.");
        body.put("topic", "PASSSPIEL");
        body.put("ageGroup", "U13");
        body.put("minPlayers", 10);
        body.put("maxPlayers", 14);
        body.put("fieldSize", "HALB");
        body.put("durationMinutes", 15);
        body.put("materials", List.of(
                Map.of("type", "HUETCHEN", "quantity", 8),
                Map.of("type", "MINITOR", "quantity", 2)));
        body.put("variants", List.of(
                Map.of("minPlayers", 8, "maxPlayers", 9, "fieldSize", "VIERTEL",
                        "description", "Nur zwei Dreiecke, ein Dauer-Anspieler")));
        return body;
    }

    public static long createExercise(String cookie, long folderId, String title) {
        return as(cookie)
                .body(exerciseBody(folderId, title))
                .when().post("/api/exercises")
                .then().statusCode(201)
                .extract().jsonPath().getLong("id");
    }

    @Test
    void uebungMitMaterialUndVarianteAnlegenUndLesen() {
        String cookie = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(cookie, "Passspiel");
        long id = createExercise(cookie, folderId, "Passdreieck mit Abschluss");

        as(cookie)
                .when().get("/api/exercises/" + id)
                .then()
                .statusCode(200)
                .body("title", is("Passdreieck mit Abschluss"))
                .body("folderName", is("Passspiel"))
                .body("topic", is("PASSSPIEL"))
                .body("minPlayers", is(10))
                .body("maxPlayers", is(14))
                .body("fieldSize", is("HALB"))
                .body("visibility", is("PRIVATE"))
                .body("own", is(true))
                .body("materials", hasSize(2))
                .body("materials.type", contains("HUETCHEN", "MINITOR"))
                .body("variants", hasSize(1))
                .body("variants[0].minPlayers", is(8))
                .body("variants[0].fieldSize", is("VIERTEL"))
                .body("createdAt", notNullValue());

        as(cookie)
                .when().get("/api/folders/" + folderId)
                .then()
                .body("exerciseCount", is(1));
    }

    @Test
    void uebungenEinesOrdnersAuflisten() {
        String cookie = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(cookie, "Aufwärmen");
        createExercise(cookie, folderId, "Zombieball");
        createExercise(cookie, folderId, "Ampelspiel");

        as(cookie)
                .queryParam("folderId", folderId)
                .when().get("/api/exercises")
                .then()
                .statusCode(200)
                .body("title", contains("Ampelspiel", "Zombieball"))
                .body("[0].variantCount", is(1));
    }

    @Test
    void minGroesserMaxLiefert400() {
        String cookie = newLoggedInUser();
        Map<String, Object> body = exerciseBody(FolderResourceTest.createFolder(cookie, "F"), "Falsch");
        body.put("minPlayers", 15);
        body.put("maxPlayers", 10);
        as(cookie).body(body).when().post("/api/exercises")
                .then()
                .statusCode(400)
                .body("violations.message", hasItem("Minimale Spielerzahl darf nicht größer als die maximale sein"));
    }

    @Test
    void ungueltigeVarianteLiefert400() {
        String cookie = newLoggedInUser();
        Map<String, Object> body = exerciseBody(FolderResourceTest.createFolder(cookie, "F"), "Falsch");
        body.put("variants", List.of(Map.of("minPlayers", 9, "maxPlayers", 6, "description", "kaputt")));
        as(cookie).body(body).when().post("/api/exercises")
                .then()
                .statusCode(400)
                .body("violations.message",
                        hasItem("Variante: minimale Spielerzahl darf nicht größer als die maximale sein"));
    }

    @Test
    void doppeltesMaterialLiefert400() {
        String cookie = newLoggedInUser();
        Map<String, Object> body = exerciseBody(FolderResourceTest.createFolder(cookie, "F"), "Falsch");
        body.put("materials", List.of(Map.of("type", "BALL", "quantity", 5), Map.of("type", "BALL", "quantity", 3)));
        as(cookie).body(body).when().post("/api/exercises")
                .then()
                .statusCode(400)
                .body("violations.message", hasItem("Jede Materialart darf nur einmal vorkommen"));
    }

    @Test
    void fehlendePflichtfelderLiefern400() {
        String cookie = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(cookie, "F");
        as(cookie).body(Map.of("folderId", folderId, "minPlayers", 4, "maxPlayers", 8))
                .when().post("/api/exercises")
                .then()
                .statusCode(400)
                .body("violations.message", hasItem("Titel fehlt"))
                .body("violations.message", hasItem("Thema fehlt"))
                .body("violations.message", hasItem("Platzgröße fehlt"));
    }

    @Test
    void uebungInFremdenOrdnerLiefert404() {
        long fremderOrdner = FolderResourceTest.createFolder(newLoggedInUser(), "Fremd");
        as(newLoggedInUser())
                .body(exerciseBody(fremderOrdner, "Einbruch"))
                .when().post("/api/exercises")
                .then()
                .statusCode(404);
    }

    @Test
    void uebungAendernErsetztVariantenUndMaterial() {
        String cookie = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(cookie, "Passspiel");
        long otherFolder = FolderResourceTest.createFolder(cookie, "Spielformen");
        long id = createExercise(cookie, folderId, "Passdreieck");

        Map<String, Object> body = exerciseBody(otherFolder, "Passdreieck XL");
        body.put("materials", List.of(Map.of("type", "BALL", "quantity", 6)));
        body.put("variants", List.of());

        as(cookie).body(body).when().put("/api/exercises/" + id)
                .then()
                .statusCode(200)
                .body("title", is("Passdreieck XL"))
                .body("folderId", is((int) otherFolder))
                .body("materials.type", contains("BALL"))
                .body("variants", hasSize(0));
    }

    @Test
    void uebungLoeschen() {
        String cookie = newLoggedInUser();
        long id = createExercise(cookie, FolderResourceTest.createFolder(cookie, "F"), "Weg damit");
        as(cookie).when().delete("/api/exercises/" + id).then().statusCode(204);
        as(cookie).when().get("/api/exercises/" + id).then().statusCode(404);
    }

    @Test
    void privateUebungIstFuerAndereUnsichtbar() {
        String owner = newLoggedInUser();
        String stranger = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(owner, "Geheim");
        long id = createExercise(owner, folderId, "Geheimtraining");

        as(stranger).when().get("/api/exercises/" + id).then().statusCode(404);
        given().when().get("/api/exercises/" + id).then().statusCode(404);
        as(stranger).body(exerciseBody(folderId, "x")).when().put("/api/exercises/" + id).then().statusCode(404);
        as(stranger).when().delete("/api/exercises/" + id).then().statusCode(404);
        as(stranger).queryParam("folderId", folderId).when().get("/api/exercises").then().statusCode(404);
    }
}
