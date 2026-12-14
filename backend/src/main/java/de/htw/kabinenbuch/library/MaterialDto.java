package de.htw.kabinenbuch.library;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Materialbedarf in Ein- und Ausgabe.
 */
public record MaterialDto(
        @NotNull(message = "Materialart fehlt")
        MaterialType type,

        @Min(value = 1, message = "Materialanzahl muss mindestens 1 sein")
        @Max(value = 99, message = "Materialanzahl darf höchstens 99 sein")
        int quantity
) {

    public static MaterialDto from(Material material) {
        return new MaterialDto(material.type, material.quantity);
    }

    public Material toEntity() {
        return new Material(type, quantity);
    }
}
