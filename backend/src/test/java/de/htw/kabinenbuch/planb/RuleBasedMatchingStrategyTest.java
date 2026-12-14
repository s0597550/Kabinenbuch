package de.htw.kabinenbuch.planb;

import de.htw.kabinenbuch.library.Exercise;
import de.htw.kabinenbuch.library.FieldSize;
import de.htw.kabinenbuch.library.Material;
import de.htw.kabinenbuch.library.MaterialType;
import de.htw.kabinenbuch.library.Topic;
import de.htw.kabinenbuch.library.Variant;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit-Tests aller Plan-B-Regeln – ohne Datenbank und ohne Quarkus.
 * Beispiel aus der Projektidee: „Passdreieck“ für 10–14 Spieler auf halbem Platz,
 * Variante 8–9 Spieler auf dem Viertelplatz.
 */
class RuleBasedMatchingStrategyTest {

    private final RuleBasedMatchingStrategy strategy = new RuleBasedMatchingStrategy();

    private static Exercise passdreieck() {
        Exercise e = new Exercise();
        e.title = "Passdreieck mit Abschluss";
        e.topic = Topic.PASSSPIEL;
        e.minPlayers = 10;
        e.maxPlayers = 14;
        e.fieldSize = FieldSize.HALB;
        e.materials.add(new Material(MaterialType.HUETCHEN, 8));
        e.materials.add(new Material(MaterialType.MINITOR, 2));
        e.variants.add(new Variant(8, 9, FieldSize.VIERTEL, "Zwei Dreiecke, ein Dauer-Anspieler"));
        e.variants.add(new Variant(6, 7, null, "Ein Dreieck, Trainer spielt mit"));
        return e;
    }

    private static Situation lage(int players, Topic topic, FieldSize field) {
        return new Situation(players, topic, field, null);
    }

    private List<Match> run(Situation situation) {
        return strategy.match(situation, List.of(passdreieck()));
    }

    @Test
    void direkterTrefferWennSpielerzahlPasst() {
        List<Match> result = run(lage(12, Topic.PASSSPIEL, FieldSize.HALB));
        assertEquals(1, result.size());
        assertTrue(result.get(0).direct());
        assertNull(result.get(0).variant());
        assertEquals(FieldSize.HALB, result.get(0).fieldSize());
    }

    @Test
    void grenzwerteGehoerenDazu() {
        assertTrue(run(lage(10, null, null)).get(0).direct());
        assertTrue(run(lage(14, null, null)).get(0).direct());
    }

    @Test
    void beispielAusDerProjektidee9SpielerViertelplatzFindetVariante() {
        List<Match> result = run(lage(9, Topic.PASSSPIEL, FieldSize.VIERTEL));
        assertEquals(1, result.size());
        Match match = result.get(0);
        assertFalse(match.direct());
        assertEquals(1, match.variantNumber());
        assertEquals("Zwei Dreiecke, ein Dauer-Anspieler", match.variant().description);
        assertEquals(FieldSize.VIERTEL, match.fieldSize());
    }

    @Test
    void varianteOhnePlatzangabeErbtPlatzDerUebung() {
        Match match = run(lage(7, null, FieldSize.HALB)).get(0);
        assertEquals(2, match.variantNumber());
        assertEquals(FieldSize.HALB, match.fieldSize());
    }

    @Test
    void varianteOhnePlatzangabePasstNichtAufKleinerenPlatz() {
        assertTrue(run(lage(7, null, FieldSize.VIERTEL)).isEmpty());
    }

    @Test
    void keinTrefferWennWederUebungNochVariantePasst() {
        assertTrue(run(lage(5, null, null)).isEmpty());
        assertTrue(run(lage(15, null, null)).isEmpty());
    }

    @Test
    void zuWenigPlatzFuehrtZurVariante() {
        // 12 Spieler passen direkt, aber auf dem Viertelplatz nicht – keine Variante für 12 → kein Treffer
        assertTrue(run(lage(12, null, FieldSize.VIERTEL)).isEmpty());
        // 9 Spieler auf ganzem Platz: Variante braucht nur Viertel → passt
        assertFalse(run(lage(9, null, FieldSize.GANZ)).get(0).direct());
    }

    @Test
    void anderesThemaWirdAusgefiltert() {
        assertTrue(run(lage(12, Topic.TORABSCHLUSS, null)).isEmpty());
        assertEquals(1, run(lage(12, null, null)).size(), "ohne Thema passt alles");
    }

    @Test
    void materialMussGedecktSein() {
        Map<MaterialType, Integer> genug = new EnumMap<>(MaterialType.class);
        genug.put(MaterialType.HUETCHEN, 10);
        genug.put(MaterialType.MINITOR, 2);
        genug.put(MaterialType.BALL, 5);
        assertEquals(1, strategy.match(new Situation(12, null, null, genug), List.of(passdreieck())).size());

        Map<MaterialType, Integer> zuWenig = new EnumMap<>(MaterialType.class);
        zuWenig.put(MaterialType.HUETCHEN, 6);
        zuWenig.put(MaterialType.MINITOR, 2);
        assertTrue(strategy.match(new Situation(12, null, null, zuWenig), List.of(passdreieck())).isEmpty());
    }

    @Test
    void fehlendeMaterialartZaehltAlsNull() {
        Map<MaterialType, Integer> ohneMinitore = new EnumMap<>(MaterialType.class);
        ohneMinitore.put(MaterialType.HUETCHEN, 20);
        assertTrue(strategy.match(new Situation(12, null, null, ohneMinitore), List.of(passdreieck())).isEmpty());
    }

    @Test
    void ohneMaterialangabeWirdMaterialNichtGeprueft() {
        assertEquals(1, run(lage(12, null, null)).size());
    }

    @Test
    void direkterTrefferHatVorrangVorVariante() {
        Exercise e = passdreieck();
        e.variants.add(0, new Variant(10, 12, FieldSize.VIERTEL, "Alternative"));
        Match match = strategy.match(lage(11, null, FieldSize.GANZ), List.of(e)).get(0);
        assertTrue(match.direct());
    }
}
