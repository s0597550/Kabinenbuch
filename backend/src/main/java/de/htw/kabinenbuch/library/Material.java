package de.htw.kabinenbuch.library;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/**
 * Materialbedarf einer Übung, z. B. 8 Hütchen.
 */
@Embeddable
public class Material {

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30)
    public MaterialType type;

    @Column(name = "quantity", nullable = false)
    public int quantity;

    public Material() {
    }

    public Material(MaterialType type, int quantity) {
        this.type = type;
        this.quantity = quantity;
    }
}
