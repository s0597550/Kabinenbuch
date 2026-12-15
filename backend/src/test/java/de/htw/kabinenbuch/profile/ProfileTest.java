package de.htw.kabinenbuch.profile;

import de.htw.kabinenbuch.library.ExerciseResourceTest;
import de.htw.kabinenbuch.library.FolderResourceTest;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import static de.htw.kabinenbuch.testsupport.TestUsers.as;
import static de.htw.kabinenbuch.testsupport.TestUsers.newLoggedInUser;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;

@QuarkusTest
class ProfileTest {

    /** Ein echtes, winziges PNG-Bild (1 × 1 Pixel). */
    private static final byte[] PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==");

    private static Map<String, Object> profile(String name, String club, String coaching, String bio) {
        Map<String, Object> body = new HashMap<>();
        body.put("displayName", name);
        body.put("club", club);
        body.put("coaching", coaching);
        body.put("bio", bio);
        return body;
    }

    @Test
    void profilAendernUndOeffentlicheSeiteZeigtNurOeffentlicheUebungen() {
        String me = newLoggedInUser();
        as(me).body(profile("Coach Batu", "Tennis Borussia Berlin", "U13 und Einzeltraining", "Passspiel-Fan"))
                .when().put("/api/profile")
                .then().statusCode(200)
                .body("displayName", is("Coach Batu"))
                .body("club", is("Tennis Borussia Berlin"));
        long myId = as(me).when().get("/api/auth/me")
                .then().statusCode(200).body("displayName", is("Coach Batu"))
                .extract().jsonPath().getLong("id");

        long folder = FolderResourceTest.createFolder(me, "Profil-Ordner");
        long shown = ExerciseResourceTest.createExercise(me, folder, "Öffentlich auf dem Profil");
        ExerciseResourceTest.createExercise(me, folder, "Bleibt privat");
        as(me).body(Map.of("visibility", "PUBLIC")).when().patch("/api/exercises/" + shown + "/visibility")
                .then().statusCode(200);

        given().when().get("/api/coaches/" + myId)
                .then().statusCode(200)
                .body("displayName", is("Coach Batu"))
                .body("coaching", is("U13 und Einzeltraining"))
                .body("bio", is("Passspiel-Fan"))
                .body("publicExerciseCount", is(1))
                .body("exercises.title", contains("Öffentlich auf dem Profil"))
                .body("exercises[0].ownerId", is((int) myId))
                .body("username", nullValue());

        // leere Felder werden gelöscht
        as(me).body(profile("Coach Batu", " ", "", null)).when().put("/api/profile")
                .then().statusCode(200).body("club", nullValue()).body("coaching", nullValue());
    }

    @Test
    void profilbildHochladenAnzeigenUndEntfernen() {
        String me = newLoggedInUser();
        String url = as(me).contentType("image/png").body(PNG)
                .when().put("/api/profile/avatar")
                .then().statusCode(200)
                .body("avatarUrl", containsString("/avatar?v="))
                .extract().path("avatarUrl");

        byte[] served = given().when().get(url)
                .then().statusCode(200).contentType("image/png")
                .header("Cache-Control", containsString("max-age"))
                .extract().asByteArray();
        assertArrayEquals(PNG, served);

        as(me).when().get("/api/auth/me").then().body("avatarUrl", is(url));

        as(me).when().delete("/api/profile/avatar").then().statusCode(200).body("avatarUrl", nullValue());
        given().when().get(url).then().statusCode(404);
    }

    @Test
    void nurEchteBilderWerdenAngenommen() {
        String me = newLoggedInUser();
        // Text, der sich als PNG ausgibt
        as(me).contentType("image/png").body("<script>alert(1)</script>".getBytes())
                .when().put("/api/profile/avatar")
                .then().statusCode(400).body("message", containsString("JPG"));
        // zu groß
        byte[] big = new byte[ProfileService.MAX_AVATAR_BYTES + 1];
        System.arraycopy(PNG, 0, big, 0, PNG.length);
        as(me).contentType("image/png").body(big).when().put("/api/profile/avatar")
                .then().statusCode(400).body("message", containsString("zu groß"));
    }

    @Test
    void ohneAnmeldungUndMitUngueltigenAngaben() {
        given().contentType(ContentType.JSON).body(profile("X", null, null, null))
                .when().put("/api/profile").then().statusCode(401);
        String me = newLoggedInUser();
        as(me).body(profile("Coach", null, null, "x".repeat(501))).when().put("/api/profile")
                .then().statusCode(400);
        as(me).body(profile(" ", null, null, null)).when().put("/api/profile").then().statusCode(400);
        given().when().get("/api/coaches/999999").then().statusCode(404);
    }

    @Test
    void uebungZeigtAutorMitProfilVerweis() {
        String me = newLoggedInUser();
        long folder = FolderResourceTest.createFolder(me, "Autor-Ordner");
        long id = ExerciseResourceTest.createExercise(me, folder, "Mit Autor");
        as(me).when().get("/api/exercises/" + id)
                .then().statusCode(200).body("ownerId", notNullValue()).body("ownerAvatarUrl", nullValue());
    }
}
