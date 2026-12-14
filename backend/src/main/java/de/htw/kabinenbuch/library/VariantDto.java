package de.htw.kabinenbuch.library;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Variante einer Übung in Ein- und Ausgabe.
 */
public record VariantDto(
        @Min(value = 1, message = "Variante: mindestens 1 Spieler")
        @Max(value = 40, message = "Variante: höchstens 40 Spieler")
        int minPlayers,

        @Min(value = 1, message = "Variante: mindestens 1 Spieler")
        @Max(value = 40, message = "Variante: höchstens 40 Spieler")
        int maxPlayers,

        FieldSize fieldSize,

        @NotBlank(message = "Variante: Beschreibung fehlt")
        @Size(max = 500, message = "Variante: Beschreibung darf höchstens 500 Zeichen lang sein")
        String description
) {

    @JsonIgnore
    @AssertTrue(message = "Variante: minimale Spielerzahl darf nicht größer als die maximale sein")
    public boolean isPlayerRangeValid() {
        return minPlayers <= maxPlayers;
    }

    public static VariantDto from(Variant variant) {
        return new VariantDto(variant.minPlayers, variant.maxPlayers, variant.fieldSize, variant.description);
    }

    public Variant toEntity() {
        return new Variant(minPlayers, maxPlayers, fieldSize, description.trim());
    }
}
