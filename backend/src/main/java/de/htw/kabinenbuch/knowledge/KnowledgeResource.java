package de.htw.kabinenbuch.knowledge;

import de.htw.kabinenbuch.library.Topic;
import de.htw.kabinenbuch.user.AppUser;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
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
 * Bereich „DFB-Wissen“: Trainingsdialoge und Spielphilosophie.
 * Lesen ist für alle offen, Anlegen/Ändern/Löschen nur mit der Rolle „admin“.
 */
@Path("/api/knowledge")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "DFB-Wissen", description = "Trainingsdialoge und Spielphilosophie")
public class KnowledgeResource {

    @Inject
    KnowledgeService service;

    @GET
    @Path("/dialogs")
    @PermitAll
    @Operation(summary = "Trainingsdialoge (neueste zuerst), optional mit Suchtext und Thema")
    public List<TrainingDialogDto> dialogs(@QueryParam("q") String text, @QueryParam("topic") Topic topic) {
        return service.dialogs(text, topic);
    }

    @GET
    @Path("/dialogs/{id}")
    @PermitAll
    @Operation(summary = "Trainingsdialog mit zugeordneten öffentlichen Übungen")
    public TrainingDialogDetailDto dialog(@PathParam("id") Long id) {
        return service.dialog(id);
    }

    @POST
    @Path("/dialogs")
    @RolesAllowed(AppUser.ROLE_ADMIN)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Trainingsdialog anlegen (nur Admins)")
    public Response createDialog(@Valid @NotNull TrainingDialogRequest request) {
        TrainingDialogDto created = service.create(request);
        return Response.created(URI.create("/api/knowledge/dialogs/" + created.id())).entity(created).build();
    }

    @PUT
    @Path("/dialogs/{id}")
    @RolesAllowed(AppUser.ROLE_ADMIN)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Trainingsdialog ändern (nur Admins)")
    public TrainingDialogDto updateDialog(@PathParam("id") Long id, @Valid @NotNull TrainingDialogRequest request) {
        return service.update(id, request);
    }

    @DELETE
    @Path("/dialogs/{id}")
    @RolesAllowed(AppUser.ROLE_ADMIN)
    @Operation(summary = "Trainingsdialog löschen (nur Admins; zugeordnete Übungen bleiben erhalten)")
    public Response deleteDialog(@PathParam("id") Long id) {
        service.delete(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/philosophy")
    @PermitAll
    @Operation(summary = "Abschnitte der Seite „Spielphilosophie“")
    public List<PhilosophySectionDto> philosophy() {
        return service.philosophy();
    }

    @POST
    @Path("/philosophy")
    @RolesAllowed(AppUser.ROLE_ADMIN)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Abschnitt anlegen (nur Admins)")
    public Response createSection(@Valid @NotNull PhilosophySectionRequest request) {
        PhilosophySectionDto created = service.createSection(request);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/philosophy/{id}")
    @RolesAllowed(AppUser.ROLE_ADMIN)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Abschnitt ändern (nur Admins)")
    public PhilosophySectionDto updateSection(@PathParam("id") Long id, @Valid @NotNull PhilosophySectionRequest request) {
        return service.updateSection(id, request);
    }

    @DELETE
    @Path("/philosophy/{id}")
    @RolesAllowed(AppUser.ROLE_ADMIN)
    @Operation(summary = "Abschnitt löschen (nur Admins)")
    public Response deleteSection(@PathParam("id") Long id) {
        service.deleteSection(id);
        return Response.noContent().build();
    }
}
