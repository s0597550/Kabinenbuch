package de.htw.kabinenbuch.planb;

import de.htw.kabinenbuch.user.CurrentUser;
import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

/**
 * Plan B: „Ich habe gerade 9 Spieler und einen Viertelplatz – was kann ich machen?“
 */
@Path("/api/planb")
@Authenticated
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Plan B", description = "Passende Übungen für die aktuelle Lage am Platz finden")
public class PlanBResource {

    @Inject
    PlanBService planBService;

    @Inject
    CurrentUser currentUser;

    @POST
    @Operation(summary = "Lage senden und passende Übungen (direkt oder mit Variante) erhalten")
    public List<PlanBMatchDto> find(@Valid @NotNull PlanBRequest request) {
        return planBService.find(currentUser.get(), request);
    }
}
