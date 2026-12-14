package de.htw.kabinenbuch.search;

import de.htw.kabinenbuch.library.ExerciseResourceTest;
import de.htw.kabinenbuch.library.FolderResourceTest;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static de.htw.kabinenbuch.testsupport.TestUsers.as;
import static de.htw.kabinenbuch.testsupport.TestUsers.newLoggedInUser;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class VisibilityAndDiscoverTest {

    /** Eindeutiges Suchwort pro Test, damit Übungen anderer Tests nicht stören. */
    private static String token() {
        return "tok" + UUID.randomUUID().toString().substring(0, 8);
    }

    private static void publish(String cookie, String type, long id) {
        as(cookie).body(Map.of("visibility", "PUBLIC"))
                .when().patch("/api/" + type + "/" + id + "/visibility")
                .then().statusCode(200).body("visibility", is("PUBLIC"));
    }

    private static long exercise(String cookie, long folderId, String title, int min, int max, String field) {
        Map<String, Object> body = ExerciseResourceTest.exerciseBody(folderId, title);
        body.put("minPlayers", min);
        body.put("maxPlayers", max);
        body.put("fieldSize", field);
        body.put("variants", List.of());
        return as(cookie).body(body).when().post("/api/exercises")
                .then().statusCode(201).extract().jsonPath().getLong("id");
    }

    @Test
    void veroeffentlichteUebungIstFuerAlleSichtbar() {
        String owner = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(owner, "Passspiel");
        String title = token() + " Passdreieck";
        long id = ExerciseResourceTest.createExercise(owner, folderId, title);

        given().queryParam("q", title).when().get("/api/discover").then().body("total", is(0));

        publish(owner, "exercises", id);

        given().when().get("/api/exercises/" + id)
                .then().statusCode(200).body("own", is(false));
        as(newLoggedInUser()).when().get("/api/exercises/" + id)
                .then().statusCode(200).body("own", is(false));
        given().queryParam("q", title).when().get("/api/discover")
                .then()
                .statusCode(200)
                .body("total", is(1))
                .body("items[0].title", is(title))
                .body("items[0].variantCount", is(1))
                .body("items[0].ownerName", notNullValue());
    }

    @Test
    void wiederPrivatMachenEntferntAusDerSuche() {
        String owner = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(owner, "F");
        String title = token();
        long id = ExerciseResourceTest.createExercise(owner, folderId, title);
        publish(owner, "exercises", id);
        as(owner).body(Map.of("visibility", "PRIVATE")).when().patch("/api/exercises/" + id + "/visibility")
                .then().statusCode(200);
        given().queryParam("q", title).when().get("/api/discover").then().body("total", is(0));
        given().when().get("/api/exercises/" + id).then().statusCode(404);
    }

    @Test
    void oeffentlicherOrdnerVeroeffentlichtAlleUebungenDarin() {
        String owner = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(owner, "Aufwärmen");
        String t = token();
        ExerciseResourceTest.createExercise(owner, folderId, t + " A");
        ExerciseResourceTest.createExercise(owner, folderId, t + " B");

        publish(owner, "folders", folderId);

        given().queryParam("q", t).when().get("/api/discover")
                .then().body("total", is(2)).body("items.title", containsInAnyOrder(t + " A", t + " B"));
    }

    @Test
    void fremdeKoennenSichtbarkeitNichtAendern() {
        String owner = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(owner, "F");
        long id = ExerciseResourceTest.createExercise(owner, folderId, token());
        String stranger = newLoggedInUser();
        as(stranger).body(Map.of("visibility", "PUBLIC")).when().patch("/api/exercises/" + id + "/visibility")
                .then().statusCode(404);
        as(stranger).body(Map.of("visibility", "PUBLIC")).when().patch("/api/folders/" + folderId + "/visibility")
                .then().statusCode(404);
        given().contentType("application/json").body(Map.of("visibility", "PUBLIC"))
                .when().patch("/api/exercises/" + id + "/visibility").then().statusCode(401);
    }

    @Test
    void ungueltigeSichtbarkeitLiefert400() {
        String owner = newLoggedInUser();
        long id = ExerciseResourceTest.createExercise(owner, FolderResourceTest.createFolder(owner, "F"), token());
        as(owner).body(Map.of("visibility", "GEHEIM")).when().patch("/api/exercises/" + id + "/visibility")
                .then().statusCode(400);
    }

    @Test
    void filterNachSpielerzahlBeruecksichtigtVarianten() {
        String owner = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(owner, "F");
        String t = token();
        // Übung 10–14 Spieler mit Variante 8–9 Spieler
        long id = ExerciseResourceTest.createExercise(owner, folderId, t + " Dreieck");
        publish(owner, "exercises", id);

        given().queryParam("q", t).queryParam("players", 12).when().get("/api/discover").then().body("total", is(1));
        given().queryParam("q", t).queryParam("players", 9).when().get("/api/discover").then().body("total", is(1));
        given().queryParam("q", t).queryParam("players", 5).when().get("/api/discover").then().body("total", is(0));
    }

    @Test
    void filterNachPlatzUndThema() {
        String owner = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(owner, "F");
        String t = token();
        publish(owner, "exercises", exercise(owner, folderId, t + " klein", 6, 8, "VIERTEL"));
        publish(owner, "exercises", exercise(owner, folderId, t + " gross", 14, 18, "GANZ"));

        given().queryParam("q", t).queryParam("field", "VIERTEL").when().get("/api/discover")
                .then().body("items.title", contains(t + " klein"));
        given().queryParam("q", t).queryParam("field", "GANZ").when().get("/api/discover")
                .then().body("total", is(2));
        given().queryParam("q", t).queryParam("topic", "PASSSPIEL").when().get("/api/discover")
                .then().body("total", is(2));
        given().queryParam("q", t).queryParam("topic", "TORWART").when().get("/api/discover")
                .then().body("total", is(0));
    }

    @Test
    void ungueltigerFilterwertLiefert400() {
        given().queryParam("players", 0).when().get("/api/discover").then().statusCode(400);
    }

    @Test
    void uebungMitVideoLinks() {
        String owner = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(owner, "F");
        Map<String, Object> body = ExerciseResourceTest.exerciseBody(folderId, token());
        body.put("mediaLinks", List.of(
                "https://youtu.be/dQw4w9WgXcQ",
                "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                "https://www.instagram.com/reel/C1a2B3c4D5e/"));
        as(owner).body(body).when().post("/api/exercises")
                .then()
                .statusCode(201)
                .body("mediaLinks", hasSize(2))
                .body("mediaLinks[0].platform", is("YOUTUBE"))
                .body("mediaLinks[0].videoId", is("dQw4w9WgXcQ"))
                .body("mediaLinks[1].platform", is("INSTAGRAM"));
    }

    @Test
    void ungueltigerVideoLinkLiefert400() {
        String owner = newLoggedInUser();
        Map<String, Object> body = ExerciseResourceTest.exerciseBody(FolderResourceTest.createFolder(owner, "F"), token());
        body.put("mediaLinks", List.of("https://example.com/video"));
        as(owner).body(body).when().post("/api/exercises")
                .then()
                .statusCode(400)
                .body("message", is("Kein gültiger YouTube- oder Instagram-Link: https://example.com/video"));
    }
}
