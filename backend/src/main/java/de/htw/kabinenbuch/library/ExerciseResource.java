package de.htw.kabinenbuch.library;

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

    @DELETE
    @Path("/{id}")
    @Authenticated
    @Operation(summary = "Übung löschen")
    public Response delete(@PathParam("id") long id) {
        exerciseService.delete(currentUser.get(), id);
        return Response.noContent().build();
    }
}
