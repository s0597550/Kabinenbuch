package de.htw.kabinenbuch.planb;

import de.htw.kabinenbuch.library.ExerciseResourceTest;
import de.htw.kabinenbuch.library.FolderResourceTest;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static de.htw.kabinenbuch.testsupport.TestUsers.as;
import static de.htw.kabinenbuch.testsupport.TestUsers.newLoggedInUser;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class PlanBResourceTest {

    @Test
    void findetEigeneUebungMitVariante() {
        String coach = newLoggedInUser();
        long folderId = FolderResourceTest.createFolder(coach, "Passspiel");
        long id = ExerciseResourceTest.createExercise(coach, folderId, "Passdreieck");

        as(coach)
                .body(Map.of("players", 9, "topic", "PASSSPIEL", "field", "VIERTEL", "includePublic", false))
                .when().post("/api/planb")
                .then()
                .statusCode(200)
                .body("[0].id", is((int) id))
                .body("[0].matchType", is("VARIANT"))
                .body("[0].variantNumber", is(1))
                .body("[0].variant.description", is("Nur zwei Dreiecke, ein Dauer-Anspieler"))
                .body("[0].neededField", is("VIERTEL"))
                .body("[0].own", is(true));
    }

    @Test
    void eigeneUebungenVorOeffentlichen() {
        String other = newLoggedInUser();
        long otherFolder = FolderResourceTest.createFolder(other, "Öffentlich");
        long publicId = ExerciseResourceTest.createExercise(other, otherFolder, "Fremdes Dreieck");
        as(other).body(Map.of("visibility", "PUBLIC")).when().patch("/api/exercises/" + publicId + "/visibility")
                .then().statusCode(200);

        String coach = newLoggedInUser();
        long ownId = ExerciseResourceTest.createExercise(coach, FolderResourceTest.createFolder(coach, "P"), "Mein Dreieck");

        List<Integer> ids = as(coach)
                .body(Map.of("players", 12))
                .when().post("/api/planb")
                .then().statusCode(200)
                .extract().jsonPath().getList("id", Integer.class);
        assertEquals((int) ownId, ids.get(0));
        assertTrue(ids.contains((int) publicId));

        as(coach)
                .body(Map.of("players", 12, "includePublic", false))
                .when().post("/api/planb")
                .then().body("id", not(hasItem((int) publicId)));
    }

    @Test
    void privateUebungenAndererWerdenNieGefunden() {
        String other = newLoggedInUser();
        long secret = ExerciseResourceTest.createExercise(other, FolderResourceTest.createFolder(other, "Geheim"), "Geheim");
        as(newLoggedInUser())
                .body(Map.of("players", 12))
                .when().post("/api/planb")
                .then().statusCode(200).body("id", not(hasItem((int) secret)));
    }

    @Test
    void materialFilter() {
        String coach = newLoggedInUser();
        long id = ExerciseResourceTest.createExercise(coach, FolderResourceTest.createFolder(coach, "P"), "Mit Material");
        // Übung braucht 8 Hütchen und 2 Minitore
        as(coach)
                .body(Map.of("players", 12, "includePublic", false,
                        "materials", List.of(Map.of("type", "HUETCHEN", "quantity", 6), Map.of("type", "MINITOR", "quantity", 2))))
                .when().post("/api/planb")
                .then().body("id", not(hasItem((int) id)));
        as(coach)
                .body(Map.of("players", 12, "includePublic", false,
                        "materials", List.of(Map.of("type", "HUETCHEN", "quantity", 8), Map.of("type", "MINITOR", "quantity", 2))))
                .when().post("/api/planb")
                .then().body("id", hasItem((int) id));
    }

    @Test
    void ungueltigeEingabenLiefern400() {
        as(newLoggedInUser()).body(Map.of("players", 0)).when().post("/api/planb").then().statusCode(400);
        as(newLoggedInUser()).body(Map.of("players", 9, "field", "RIESIG")).when().post("/api/planb").then().statusCode(400);
    }

    @Test
    void nurMitAnmeldung() {
        given().contentType("application/json").body(Map.of("players", 9)).when().post("/api/planb")
                .then().statusCode(401);
    }
}
