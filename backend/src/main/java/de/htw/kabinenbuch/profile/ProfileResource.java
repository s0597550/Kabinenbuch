package de.htw.kabinenbuch.profile;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Einstellungen: eigenes Profil und Profilbild.
 */
@Path("/api/profile")
@Authenticated
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Profil", description = "Eigene Profilangaben und Profilbild")
public class ProfileResource {

    @Inject
    ProfileService profileService;

    @GET
    @Operation(summary = "Eigenes Profil")
    public ProfileDto get() {
        return profileService.mine();
    }

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Anzeigename, Verein, „Ich trainiere“ und „Über mich“ ändern")
    public ProfileDto update(@Valid @NotNull ProfileRequest request) {
        return profileService.update(request);
    }

    @PUT
    @Path("/avatar")
    @Consumes({"image/jpeg", "image/png", "image/webp"})
    @Operation(summary = "Profilbild hochladen (JPG, PNG oder WebP, höchstens 300 KB)")
    public ProfileDto uploadAvatar(@HeaderParam(HttpHeaders.CONTENT_TYPE) String contentType, byte[] data) {
        return profileService.saveAvatar(contentType, data);
    }

    @DELETE
    @Path("/avatar")
    @Operation(summary = "Profilbild entfernen")
    public ProfileDto deleteAvatar() {
        return profileService.deleteAvatar();
    }
}
