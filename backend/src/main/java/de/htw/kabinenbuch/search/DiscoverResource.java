package de.htw.kabinenbuch.search;

import de.htw.kabinenbuch.library.AgeGroup;
import de.htw.kabinenbuch.library.FieldSize;
import de.htw.kabinenbuch.library.Topic;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Öffentliche Suche für die Startseite – auch ohne Anmeldung nutzbar.
 */
@Path("/api/discover")
@PermitAll
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Entdecken", description = "Öffentliche Übungen suchen und filtern")
public class DiscoverResource {

    @Inject
    SearchService searchService;

    @GET
    @Operation(summary = "Öffentliche Übungen mit Filtern (alle Parameter optional)")
    public DiscoverPage discover(
            @QueryParam("q") String text,
            @QueryParam("topic") Topic topic,
            @QueryParam("age") AgeGroup ageGroup,
            @QueryParam("players") @Min(value = 1, message = "Spielerzahl mindestens 1")
            @Max(value = 40, message = "Spielerzahl höchstens 40") Integer players,
            @QueryParam("field") FieldSize field,
            @QueryParam("sort") @DefaultValue("neu") String sort,
            @QueryParam("page") @DefaultValue("0") @Min(0) int page,
            @QueryParam("size") @DefaultValue("20") @Min(1) @Max(50) int size) {
        boolean popular = "beliebt".equals(sort);
        return searchService.discover(new DiscoverFilter(text, topic, ageGroup, players, field, popular, null, null), page, size);
    }

    @GET
    @Path("/stats")
    @Operation(summary = "Kennzahlen für die Startseite: öffentliche Übungen und teilende Trainer")
    public CommunityStats stats() {
        return searchService.stats();
    }
}
