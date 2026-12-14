package de.htw.kabinenbuch.library;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

/**
 * Variante einer Übung für eine andere Spielerzahl,
 * z. B. „8–9 Spieler: nur zwei Dreiecke, ein Dauer-Anspieler“.
 */
@Embeddable
public class Variant {

    @Column(name = "min_players", nullable = false)
    public int minPlayers;

    @Column(name = "max_players", nullable = false)
    public int maxPlayers;

    /** Optional: abweichende Platzgröße; null = wie bei der Übung. */
    @Enumerated(EnumType.STRING)
    @Column(name = "field_size", length = 10)
    public FieldSize fieldSize;

    @Column(name = "description", nullable = false, length = 500)
    public String description;

    public Variant() {
    }

    public Variant(int minPlayers, int maxPlayers, FieldSize fieldSize, String description) {
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.fieldSize = fieldSize;
        this.description = description;
    }
}
