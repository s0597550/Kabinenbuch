package de.htw.kabinenbuch.info;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/**
 * Einfacher Endpunkt, mit dem das Frontend prüft, ob das Backend erreichbar ist.
 */
@Path("/api/info")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Info", description = "Status der Anwendung")
public class InfoResource {

    @ConfigProperty(name = "quarkus.application.name")
    String name;

    @ConfigProperty(name = "quarkus.application.version", defaultValue = "dev")
    String version;

    @GET
    @Operation(summary = "Name, Version und Status der Anwendung")
    public AppInfo info() {
        return new AppInfo(name, version, "ok");
    }
}
