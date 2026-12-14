package de.htw.kabinenbuch.library;

import de.htw.kabinenbuch.user.CurrentUser;
import de.htw.kabinenbuch.visibility.VisibilityRequest;
import io.quarkus.security.Authenticated;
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
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.net.URI;
import java.util.List;

/**
 * REST-Endpunkte für die eigenen Ordner.
 */
@Path("/api/folders")
@Authenticated
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Ordner", description = "Eigene Ordner verwalten")
public class FolderResource {

    @Inject
    FolderService folderService;

    @Inject
    CurrentUser currentUser;

    @GET
    @Operation(summary = "Eigene Ordner mit Anzahl der Übungen")
    public List<FolderDto> list() {
        return folderService.listOwn(currentUser.get());
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Einen Ordner anzeigen")
    public FolderDto get(@PathParam("id") long id) {
        return folderService.get(currentUser.get(), id);
    }

    @POST
    @Operation(summary = "Ordner anlegen")
    public Response create(@Valid @NotNull FolderRequest request) {
        FolderDto created = folderService.create(currentUser.get(), request);
        return Response.created(URI.create("/api/folders/" + created.id())).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Ordner umbenennen oder Beschreibung ändern")
    public FolderDto update(@PathParam("id") long id, @Valid @NotNull FolderRequest request) {
        return folderService.update(currentUser.get(), id, request);
    }

    @PATCH
    @Path("/{id}/visibility")
    @Operation(summary = "Ordner veröffentlichen oder privat machen")
    public FolderDto setVisibility(@PathParam("id") long id, @Valid @NotNull VisibilityRequest request) {
        return folderService.setVisibility(currentUser.get(), id, request.visibility());
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Ordner samt Übungen löschen")
    public Response delete(@PathParam("id") long id) {
        folderService.delete(currentUser.get(), id);
        return Response.noContent().build();
    }
}
