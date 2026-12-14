package de.htw.kabinenbuch.library;

import de.htw.kabinenbuch.community.CommunityService;
import de.htw.kabinenbuch.community.CopyRequest;
import de.htw.kabinenbuch.community.RateRequest;
import de.htw.kabinenbuch.community.RatingSummary;
import de.htw.kabinenbuch.user.CurrentUser;
import de.htw.kabinenbuch.visibility.VisibilityRequest;
import io.quarkus.security.Authenticated;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.net.URI;
import java.util.List;

/**
 * REST-Endpunkte für Übungen.
 */
@Path("/api/exercises")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Übungen", description = "Übungen anlegen, anzeigen, ändern und löschen")
public class ExerciseResource {

    @Inject
    ExerciseService exerciseService;

    @Inject
    CommunityService communityService;

    @Inject
    CurrentUser currentUser;

    @GET
    @Authenticated
    @Operation(summary = "Übungen eines Ordners")
    public List<ExerciseSummaryDto> listInFolder(@NotNull(message = "folderId fehlt") @QueryParam("folderId") Long folderId) {
        return exerciseService.listInFolder(currentUser.get(), folderId);
    }

    @GET
    @Path("/{id}")
    @PermitAll
    @Operation(summary = "Eine Übung anzeigen (eigene oder öffentliche)")
    public ExerciseDto get(@PathParam("id") long id) {
        return exerciseService.get(currentUser.find().orElse(null), id);
    }

    @POST
    @Authenticated
    @Operation(summary = "Übung anlegen")
    public Response create(@Valid @NotNull ExerciseRequest request) {
        ExerciseDto created = exerciseService.create(currentUser.get(), request);
        return Response.created(URI.create("/api/exercises/" + created.id())).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    @Authenticated
    @Operation(summary = "Übung ändern (auch in einen anderen eigenen Ordner verschieben)")
    public ExerciseDto update(@PathParam("id") long id, @Valid @NotNull ExerciseRequest request) {
        return exerciseService.update(currentUser.get(), id, request);
    }

    @PATCH
    @Path("/{id}/visibility")
    @Authenticated
    @Operation(summary = "Übung veröffentlichen oder privat machen")
    public ExerciseDto setVisibility(@PathParam("id") long id, @Valid @NotNull VisibilityRequest request) {
        return exerciseService.setVisibility(currentUser.get(), id, request.visibility());
    }

    @PUT
    @Path("/{id}/rating")
    @Authenticated
    @Operation(summary = "Öffentliche Übung bewerten: 1 = Daumen hoch, -1 = Daumen runter")
    public RatingSummary rate(@PathParam("id") long id, @Valid @NotNull RateRequest request) {
        return communityService.rate(currentUser.get(), id, request.value());
    }

    @DELETE
    @Path("/{id}/rating")
    @Authenticated
    @Operation(summary = "Eigene Bewertung zurücknehmen")
    public RatingSummary removeRating(@PathParam("id") long id) {
        return communityService.removeRating(currentUser.get(), id);
    }

    @POST
    @Path("/{id}/copy")
    @Authenticated
    @Operation(summary = "Übung als private Kopie in einen eigenen Ordner übernehmen")
    public Response copy(@PathParam("id") long id, @Valid @NotNull CopyRequest request) {
        ExerciseDto copy = communityService.copy(currentUser.get(), id, request.folderId());
        return Response.created(URI.create("/api/exercises/" + copy.id())).entity(copy).build();
    }

    @DELETE
    @Path("/{id}")
    @Authenticated
    @Operation(summary = "Übung löschen")
    public Response delete(@PathParam("id") long id) {
        exerciseService.delete(currentUser.get(), id);
        return Response.noContent().build();
    }
}
