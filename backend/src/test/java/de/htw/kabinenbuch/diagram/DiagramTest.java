package de.htw.kabinenbuch.diagram;

import de.htw.kabinenbuch.library.ExerciseResourceTest;
import de.htw.kabinenbuch.library.FolderResourceTest;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static de.htw.kabinenbuch.testsupport.TestUsers.as;
import static de.htw.kabinenbuch.testsupport.TestUsers.newLoggedInUser;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

@QuarkusTest
class DiagramTest {

    private static Map<String, Object> el(String type, double x, double y) {
        Map<String, Object> m = new HashMap<>();
        m.put("type", type);
        m.put("x", x);
        m.put("y", y);
        return m;
    }

    private static Map<String, Object> arrow(String type, double x, double y, double x2, double y2) {
        Map<String, Object> m = el(type, x, y);
        m.put("x2", x2);
        m.put("y2", y2);
        return m;
    }

    private static Map<String, Object> bodyWith(long folderId, List<Map<String, Object>> elements) {
        Map<String, Object> body = ExerciseResourceTest.exerciseBody(folderId, "Mit Skizze");
        body.put("diagram", Map.of("version", 1, "elements", elements));
        return body;
    }

    @Test
    void skizzeWirdGespeichertUndGeliefert() {
        String coach = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(coach, "Skizzen");
        Map<String, Object> text = el("TEXT", 50, 5);
        text.put("label", "Zone A");
        Map<String, Object> player = el("PLAYER_A", 20, 30);
        player.put("label", "7");
        List<Map<String, Object>> elements = List.of(
                player, el("PLAYER_B", 40, 30), el("CONE", 10, 10), el("BALL", 21, 31),
                arrow("ARROW_PASS", 20, 30, 40, 30), arrow("ARROW_RUN", 40, 30, 60, 50), text);

        long id = as(coach).body(bodyWith(folderId, elements)).when().post("/api/exercises")
                .then().statusCode(201)
                .body("diagram.version", is(1))
                .body("diagram.elements", hasSize(7))
                .extract().jsonPath().getLong("id");

        as(coach).when().get("/api/exercises/" + id)
                .then()
                .body("diagram.elements[0].type", is("PLAYER_A"))
                .body("diagram.elements[0].label", is("7"))
                .body("diagram.elements[4].x2", is(40.0f))
                .body("diagram.elements[2].x2", nullValue());
    }

    @Test
    void leereSkizzeWirdAlsKeineSkizzeGespeichert() {
        String coach = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(coach, "F");
        as(coach).body(bodyWith(folderId, List.of())).when().post("/api/exercises")
                .then().statusCode(201).body("diagram", nullValue());
    }

    @Test
    void elementAusserhalbDesFeldsLiefert400() {
        String coach = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(coach, "F");
        as(coach).body(bodyWith(folderId, List.of(el("CONE", 120, 10)))).when().post("/api/exercises")
                .then().statusCode(400)
                .body("violations.message", hasItem("Skizze: Element liegt außerhalb des Spielfelds"));
    }

    @Test
    void pfeilOhneEndpunktLiefert400() {
        String coach = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(coach, "F");
        as(coach).body(bodyWith(folderId, List.of(el("ARROW_PASS", 10, 10)))).when().post("/api/exercises")
                .then().statusCode(400)
                .body("violations.message", hasItem("Skizze: Ein Pfeil braucht einen Endpunkt"));
    }

    @Test
    void textOhneBeschriftungLiefert400() {
        String coach = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(coach, "F");
        as(coach).body(bodyWith(folderId, List.of(el("TEXT", 10, 10)))).when().post("/api/exercises")
                .then().statusCode(400)
                .body("violations.message", hasItem("Skizze: Ein Textfeld braucht eine Beschriftung"));
    }

    @Test
    void zuVieleElementeLiefern400() {
        String coach = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(coach, "F");
        List<Map<String, Object>> many = new ArrayList<>();
        for (int i = 0; i <= DiagramValidator.MAX_ELEMENTS; i++) {
            many.add(el("CONE", i % 100, 50));
        }
        as(coach).body(bodyWith(folderId, many)).when().post("/api/exercises")
                .then().statusCode(400);
    }

    @Test
    void unbekannteVersionLiefert400() {
        String coach = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(coach, "F");
        Map<String, Object> body = ExerciseResourceTest.exerciseBody(folderId, "X");
        body.put("diagram", Map.of("version", 99, "elements", List.of(el("CONE", 1, 1))));
        as(coach).body(body).when().post("/api/exercises").then().statusCode(400);
    }
}
