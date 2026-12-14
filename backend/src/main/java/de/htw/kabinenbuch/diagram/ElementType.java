package de.htw.kabinenbuch.diagram;

/**
 * Elemente, die im Übungsersteller auf das Spielfeld gesetzt werden können.
 */
public enum ElementType {
    /** Spieler Team A (blau) */
    PLAYER_A,
    /** Spieler Team B (rot) */
    PLAYER_B,
    /** Hütchen */
    CONE,
    BALL,
    /** großes Tor */
    GOAL,
    MINIGOAL,
    /** Pass / Ballweg – durchgezogener Pfeil */
    ARROW_PASS,
    /** Laufweg ohne Ball – gestrichelter Pfeil */
    ARROW_RUN,
    TEXT;

    public boolean isArrow() {
        return this == ARROW_PASS || this == ARROW_RUN;
    }
}
