package de.htw.kabinenbuch.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Eingabe für die Registrierung. Die Regeln werden serverseitig geprüft (Bean Validation).
 */
public record RegisterRequest(
        @NotBlank(message = "Benutzername fehlt")
        @Size(min = 3, max = 30, message = "Benutzername muss 3 bis 30 Zeichen lang sein")
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$",
                message = "Benutzername darf nur Buchstaben, Zahlen, Punkt, Unterstrich und Bindestrich enthalten")
        String username,

        @NotBlank(message = "Passwort fehlt")
        @Size(min = 8, max = 100, message = "Passwort muss mindestens 8 Zeichen lang sein")
        String password,

        @NotBlank(message = "Anzeigename fehlt")
        @Size(max = 60, message = "Anzeigename darf höchstens 60 Zeichen lang sein")
        String displayName
) {
}
