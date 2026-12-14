package de.htw.kabinenbuch.community;

import de.htw.kabinenbuch.library.ExerciseResourceTest;
import de.htw.kabinenbuch.library.FolderResourceTest;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static de.htw.kabinenbuch.testsupport.TestUsers.as;
import static de.htw.kabinenbuch.testsupport.TestUsers.newLoggedInUser;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

@QuarkusTest
class CommunityTest {

    /** Legt beim Besitzer eine öffentliche Übung an und liefert ihre ID. */
    private static long publicExercise(String owner, String title) {
        String folderName = "Öffentlich " + UUID.randomUUID().toString().substring(0, 6);
        long id = ExerciseResourceTest.createExercise(owner, FolderResourceTest.createFolder(owner, folderName), title);
        as(owner).body(Map.of("visibility", "PUBLIC")).when().patch("/api/exercises/" + id + "/visibility")
                .then().statusCode(200);
        return id;
    }

    @Test
    void daumenHochRunterUndZuruecknehmen() {
        long id = publicExercise(newLoggedInUser(), "Bewertbar");
        String fan = newLoggedInUser();
        String critic = newLoggedInUser();

        as(fan).body(Map.of("value", 1)).when().put("/api/exercises/" + id + "/rating")
                .then().statusCode(200).body("likeCount", is(1)).body("dislikeCount", is(0)).body("myRating", is(1));
        as(critic).body(Map.of("value", -1)).when().put("/api/exercises/" + id + "/rating")
                .then().statusCode(200).body("likeCount", is(1)).body("dislikeCount", is(1));

        // Meinung ändern: aus Daumen runter wird Daumen hoch – weiterhin nur eine Stimme
        as(critic).body(Map.of("value", 1)).when().put("/api/exercises/" + id + "/rating")
                .then().body("likeCount", is(2)).body("dislikeCount", is(0));

        as(fan).when().get("/api/exercises/" + id).then().body("myRating", is(1)).body("likeCount", is(2));

        as(fan).when().delete("/api/exercises/" + id + "/rating")
                .then().statusCode(200).body("likeCount", is(1)).body("myRating", nullValue());
    }

    @Test
    void eigeneUebungNichtBewertbar() {
        String owner = newLoggedInUser();
        long id = publicExercise(owner, "Eigene");
        as(owner).body(Map.of("value", 1)).when().put("/api/exercises/" + id + "/rating")
                .then().statusCode(400).body("message", is("Eigene Übungen kannst du nicht bewerten"));
    }

    @Test
    void privateUebungNichtBewertbar() {
        String owner = newLoggedInUser();
        long id = ExerciseResourceTest.createExercise(owner, FolderResourceTest.createFolder(owner, "P"), "Privat");
        as(newLoggedInUser()).body(Map.of("value", 1)).when().put("/api/exercises/" + id + "/rating")
                .then().statusCode(404);
    }

    @Test
    void ungueltigerWertLiefert400() {
        long id = publicExercise(newLoggedInUser(), "X");
        as(newLoggedInUser()).body(Map.of("value", 5)).when().put("/api/exercises/" + id + "/rating")
                .then().statusCode(400);
        given().contentType("application/json").body(Map.of("value", 1)).when().put("/api/exercises/" + id + "/rating")
                .then().statusCode(401);
    }

    @Test
    void uebernehmenErstelltPrivateKopieMitVerweis() {
        String owner = newLoggedInUser();
        String title = "Original " + UUID.randomUUID().toString().substring(0, 6);
        long original = publicExercise(owner, title);

        String coach = newLoggedInUser();
        long myFolder = FolderResourceTest.createFolder(coach, "Gesammelt");
        long copyId = as(coach).body(Map.of("folderId", myFolder))
                .when().post("/api/exercises/" + original + "/copy")
                .then()
                .statusCode(201)
                .body("title", is(title))
                .body("folderId", is((int) myFolder))
                .body("visibility", is("PRIVATE"))
                .body("own", is(true))
                .body("basedOnId", is((int) original))
                .body("basedOnTitle", is(title))
                .body("variants[0].minPlayers", is(8))
                .body("materials.type", contains("HUETCHEN", "MINITOR"))
                .extract().jsonPath().getLong("id");

        given().when().get("/api/exercises/" + original).then().body("copyCount", is(1));

        // Kopie ist unabhängig vom Original bearbeitbar
        as(coach).body(ExerciseResourceTest.exerciseBody(myFolder, "Meine Version"))
                .when().put("/api/exercises/" + copyId).then().statusCode(200).body("title", is("Meine Version"));
        given().when().get("/api/exercises/" + original).then().body("title", is(title));

        // Löscht man die Kopie, sinkt der Zähler wieder
        as(coach).when().delete("/api/exercises/" + copyId).then().statusCode(204);
        given().when().get("/api/exercises/" + original).then().body("copyCount", is(0));
    }

    @Test
    void uebernehmenNurInEigenenOrdner() {
        long original = publicExercise(newLoggedInUser(), "X");
        long fremderOrdner = FolderResourceTest.createFolder(newLoggedInUser(), "Fremd");
        as(newLoggedInUser()).body(Map.of("folderId", fremderOrdner))
                .when().post("/api/exercises/" + original + "/copy")
                .then().statusCode(404);
    }

    @Test
    void sortierungNachBeliebtheit() {
        String token = "pop" + UUID.randomUUID().toString().substring(0, 6);
        String owner = newLoggedInUser();
        long weniger = publicExercise(owner, token + " weniger");
        long beliebt = publicExercise(owner, token + " beliebt");
        as(newLoggedInUser()).body(Map.of("value", 1)).when().put("/api/exercises/" + beliebt + "/rating").then().statusCode(200);
        as(newLoggedInUser()).body(Map.of("value", 1)).when().put("/api/exercises/" + beliebt + "/rating").then().statusCode(200);
        as(newLoggedInUser()).body(Map.of("value", -1)).when().put("/api/exercises/" + weniger + "/rating").then().statusCode(200);

        given().queryParam("q", token).queryParam("sort", "beliebt").when().get("/api/discover")
                .then().body("items.title", contains(token + " beliebt", token + " weniger"))
                .body("items[0].likeCount", is(2));
    }
}
