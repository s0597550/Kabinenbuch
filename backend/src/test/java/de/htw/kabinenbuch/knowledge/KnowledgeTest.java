package de.htw.kabinenbuch.knowledge;

import de.htw.kabinenbuch.library.ExerciseResourceTest;
import de.htw.kabinenbuch.library.FolderResourceTest;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static de.htw.kabinenbuch.testsupport.TestUsers.COOKIE;
import static de.htw.kabinenbuch.testsupport.TestUsers.PASSWORD;
import static de.htw.kabinenbuch.testsupport.TestUsers.as;
import static de.htw.kabinenbuch.testsupport.TestUsers.newLoggedInUser;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;

@QuarkusTest
class KnowledgeTest {

    /** In application.properties für Tests als Admin eingetragen. */
    private static final String ADMIN = "kb_admin_test";

    private static String adminCookie() {
        int status = given().contentType(ContentType.JSON)
                .body(Map.of("username", ADMIN, "password", PASSWORD, "displayName", "Admin"))
                .when().post("/api/auth/register").statusCode();
        if (status != 201 && status != 409) {
            throw new IllegalStateException("Admin konnte nicht registriert werden: " + status);
        }
        return given().contentType(ContentType.URLENC)
                .formParam("username", ADMIN).formParam("password", PASSWORD)
                .when().post("/api/auth/login").then().statusCode(200).extract().cookie(COOKIE);
    }

    private static Map<String, Object> dialog(int number, String title) {
        Map<String, Object> body = new HashMap<>();
        body.put("number", number);
        body.put("title", title);
        body.put("period", "Frühjahr 2027");
        body.put("summary", "Eigene Zusammenfassung");
        body.put("keyPoints", "Erster Punkt\nZweiter Punkt");
        body.put("topic", "PASSSPIEL");
        body.put("sourceUrl", "https://www.dfb.de/");
        return body;
    }

    private static long dialogIdByNumber(int number) {
        List<Map<String, Object>> all = given().when().get("/api/knowledge/dialogs").then().statusCode(200)
                .extract().jsonPath().getList("$");
        return all.stream().filter(d -> ((Number) d.get("number")).intValue() == number)
                .map(d -> ((Number) d.get("id")).longValue()).findFirst().orElseThrow();
    }

    private static int freeNumber() {
        return ThreadLocalRandom.current().nextInt(100, 999);
    }

    @Test
    void startinhalteSindFuerAlleLesbarUndDurchsuchbar() {
        given().when().get("/api/knowledge/dialogs")
                .then().statusCode(200)
                .body("size()", greaterThanOrEqualTo(9))
                .body("number", hasItem(1))
                .body("number", hasItem(9))
                .body("sourceUrl", everyItem(startsWith("https://")));

        given().queryParam("q", "spielbeschleuniger").when().get("/api/knowledge/dialogs")
                .then().statusCode(200).body("size()", is(1)).body("[0].number", is(9));

        given().queryParam("topic", "SPIELAUFBAU").when().get("/api/knowledge/dialogs")
                .then().statusCode(200).body("number", hasItem(7)).body("topic", everyItem(is("SPIELAUFBAU")));

        long fifth = dialogIdByNumber(5);
        given().when().get("/api/knowledge/dialogs/" + fifth)
                .then().statusCode(200)
                .body("dialog.heldOn", is("2024-05-06"))
                .body("dialog.keyPoints.size()", greaterThanOrEqualTo(3));

        given().when().get("/api/knowledge/philosophy")
                .then().statusCode(200)
                .body("size()", greaterThanOrEqualTo(8))
                .body("[0].title", is("Was ist die Trainingsphilosophie Deutschland?"));
    }

    @Test
    void nurAdminsDuerfenBearbeiten() {
        Map<String, Object> body = dialog(freeNumber(), "Nicht erlaubt");
        given().contentType(ContentType.JSON).body(body).when().post("/api/knowledge/dialogs").then().statusCode(401);
        String coach = newLoggedInUser();
        as(coach).body(body).when().post("/api/knowledge/dialogs").then().statusCode(403);
        as(coach).when().get("/api/auth/me").then().body("admin", is(false));
        as(coach).body(Map.of("position", 1, "title", "X", "body", "Y")).when().post("/api/knowledge/philosophy")
                .then().statusCode(403);
    }

    @Test
    void adminPflegtTrainingsdialogeUndPhilosophie() {
        String admin = adminCookie();
        as(admin).when().get("/api/auth/me").then().body("admin", is(true));

        int number = freeNumber();
        long id = as(admin).body(dialog(number, "Neuer Dialog")).when().post("/api/knowledge/dialogs")
                .then().statusCode(201).body("keyPoints.size()", is(2))
                .extract().jsonPath().getLong("id");

        as(admin).body(dialog(1, "Doppelte Nummer")).when().post("/api/knowledge/dialogs").then().statusCode(409);
        Map<String, Object> invalid = dialog(freeNumber(), "Ohne https");
        invalid.put("sourceUrl", "javascript:alert(1)");
        as(admin).body(invalid).when().post("/api/knowledge/dialogs").then().statusCode(400);

        as(admin).body(dialog(number, "Umbenannt")).when().put("/api/knowledge/dialogs/" + id)
                .then().statusCode(200).body("title", is("Umbenannt"));
        as(admin).when().delete("/api/knowledge/dialogs/" + id).then().statusCode(204);
        given().when().get("/api/knowledge/dialogs/" + id).then().statusCode(404);

        long section = as(admin).body(Map.of("position", 999, "title", "Eigener Abschnitt", "body", "Text"))
                .when().post("/api/knowledge/philosophy").then().statusCode(201)
                .extract().jsonPath().getLong("id");
        as(admin).body(Map.of("position", 999, "title", "Geändert", "body", "Neuer Text"))
                .when().put("/api/knowledge/philosophy/" + section).then().statusCode(200).body("title", is("Geändert"));
        as(admin).when().delete("/api/knowledge/philosophy/" + section).then().statusCode(204);
    }

    @Test
    void uebungLaesstSichEinemDialogZuordnen() {
        String coach = newLoggedInUser();
        long folder = FolderResourceTest.createFolder(coach, "TD-Ordner");
        long dialogId = dialogIdByNumber(9);
        String title = "Tempo-Rondo " + freeNumber();

        Map<String, Object> body = ExerciseResourceTest.exerciseBody(folder, title);
        body.put("trainingDialogId", dialogId);
        long exercise = as(coach).body(body).when().post("/api/exercises")
                .then().statusCode(201)
                .body("trainingDialog.number", is(9))
                .body("trainingDialog.title", is("Spielbeschleuniger"))
                .extract().jsonPath().getLong("id");

        // privat: erscheint noch nicht beim Dialog
        given().when().get("/api/knowledge/dialogs/" + dialogId).then().body("exercises.title", not(hasItem(title)));
        as(coach).body(Map.of("visibility", "PUBLIC")).when().patch("/api/exercises/" + exercise + "/visibility")
                .then().statusCode(200);
        given().when().get("/api/knowledge/dialogs/" + dialogId)
                .then().statusCode(200)
                .body("exercises.title", hasItem(title))
                .body("dialog.exerciseCount", greaterThanOrEqualTo(1));

        Map<String, Object> wrong = ExerciseResourceTest.exerciseBody(folder, "Falscher Dialog");
        wrong.put("trainingDialogId", 99_999_999);
        as(coach).body(wrong).when().post("/api/exercises").then().statusCode(400);
    }

    @Test
    void geloeschterDialogLaesstDieUebungBestehen() {
        String admin = adminCookie();
        long dialogId = as(admin).body(dialog(freeNumber(), "Wird gelöscht")).when().post("/api/knowledge/dialogs")
                .then().statusCode(201).extract().jsonPath().getLong("id");
        String coach = newLoggedInUser();
        long folder = FolderResourceTest.createFolder(coach, "Lösch-Ordner");
        Map<String, Object> body = ExerciseResourceTest.exerciseBody(folder, "Bleibt bestehen");
        body.put("trainingDialogId", dialogId);
        long exercise = as(coach).body(body).when().post("/api/exercises")
                .then().statusCode(201).body("trainingDialog", notNullValue())
                .extract().jsonPath().getLong("id");

        as(admin).when().delete("/api/knowledge/dialogs/" + dialogId).then().statusCode(204);
        as(coach).when().get("/api/exercises/" + exercise)
                .then().statusCode(200).body("trainingDialog", nullValue());
    }
}
