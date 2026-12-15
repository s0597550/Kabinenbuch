package de.htw.kabinenbuch.profile;

import de.htw.kabinenbuch.common.NotFoundException;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Öffentliche Trainerseiten – auch ohne Anmeldung sichtbar, wie die öffentlichen Übungen.
 */
@Path("/api/coaches")
@PermitAll
@Tag(name = "Trainer", description = "Öffentliche Profilseiten von Trainern")
public class CoachResource {

    @Inject
    ProfileService profileService;

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Profil eines Trainers mit seinen öffentlichen Übungen")
    public CoachProfileDto coach(@PathParam("id") Long id) {
        return profileService.coach(id);
    }

    @GET
    @Path("/{id}/avatar")
    @Produces({"image/jpeg", "image/png", "image/webp"})
    @Operation(summary = "Profilbild eines Trainers")
    public Response avatar(@PathParam("id") Long id) {
        UserAvatar avatar = profileService.avatarOf(id)
                .orElseThrow(() -> new NotFoundException("Kein Profilbild vorhanden"));
        // Die Adresse enthält eine Version (?v=…) – ein neues Bild hat eine neue Adresse, daher lange zwischenspeichern
        return Response.ok(avatar.data, avatar.contentType)
                .header("Cache-Control", "public, max-age=31536000, immutable")
                .header("X-Content-Type-Options", "nosniff")
                .build();
    }
}
