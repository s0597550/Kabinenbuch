package de.htw.kabinenbuch.diagram;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.htw.kabinenbuch.common.BadRequestException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Prüft Spielfeldskizzen und wandelt sie zwischen Objekt und gespeichertem JSON um.
 * Einzelne Felder prüft Bean Validation; hier kommen die Regeln für die ganze Skizze dazu.
 */
@ApplicationScoped
public class DiagramValidator {

    public static final int MAX_ELEMENTS = 80;
    public static final int CURRENT_VERSION = 1;

    @Inject
    ObjectMapper mapper;

    /** Prüft die Skizze und liefert das zu speichernde JSON; null bleibt null (keine Skizze). */
    public String toJson(DiagramDto diagram) {
        if (diagram == null || diagram.elements().isEmpty()) {
            return null;
        }
        if (diagram.version() != CURRENT_VERSION) {
            throw new BadRequestException("Skizze: unbekannte Formatversion " + diagram.version());
        }
        try {
            return mapper.writeValueAsString(diagram);
        } catch (JsonProcessingException e) {
            throw new BadRequestException("Skizze konnte nicht gespeichert werden");
        }
    }

    /** Liest gespeichertes JSON; defekte Daten führen nicht zum Absturz, sondern zu „keine Skizze“. */
    public DiagramDto fromJson(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return mapper.readValue(json, DiagramDto.class);
        } catch (JsonProcessingException e) {
            return null;
        }
    }
}
