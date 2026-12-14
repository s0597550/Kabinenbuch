package de.htw.kabinenbuch.user;

import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.net.URI;

/**
 * REST-Endpunkte für Konto und Anmeldung.
 * <p>
 * Das eigentliche Anmelden übernimmt die Formular-Authentifizierung von Quarkus:
 * {@code POST /api/auth/login} mit den Formularfeldern {@code username} und {@code password}
 * (siehe application.properties). Bei Erfolg setzt Quarkus ein verschlüsseltes Login-Cookie.
 */
@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Konto", description = "Registrieren, Anmelden, Abmelden")
public class AuthResource {

    @Inject
    UserService userService;

    @Inject
    SecurityIdentity identity;

    @ConfigProperty(name = "quarkus.http.auth.form.cookie-name", defaultValue = "quarkus-credential")
    String cookieName;

    @POST
    @Path("/register")
    @PermitAll
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Neues Konto anlegen")
    public Response register(@Valid @NotNull RegisterRequest request) {
        AppUser user = userService.register(request);
        return Response.created(URI.create("/api/auth/me")).entity(UserDto.from(user)).build();
    }

    @GET
    @Path("/me")
    @Authenticated
    @Operation(summary = "Aktuell angemeldeter Nutzer")
    public UserDto me() {
        return UserDto.from(userService.getByUsername(identity.getPrincipal().getName()));
    }

    @POST
    @Path("/logout")
    @PermitAll
    @Operation(summary = "Abmelden (löscht das Login-Cookie)")
    public Response logout() {
        NewCookie expired = new NewCookie.Builder(cookieName)
                .path("/")
                .value("")
                .maxAge(0)
                .httpOnly(true)
                .build();
        return Response.noContent().cookie(expired).build();
    }
}
