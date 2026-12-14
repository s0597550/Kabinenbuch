package de.htw.kabinenbuch.planb;

import com.fasterxml.jackson.annotation.JsonIgnore;
import de.htw.kabinenbuch.library.FieldSize;
import de.htw.kabinenbuch.library.MaterialDto;
import de.htw.kabinenbuch.library.MaterialType;
import de.htw.kabinenbuch.library.Topic;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Eingabe für Plan B: die Lage am Platz.
 *
 * @param materials     verfügbares Material; null oder weggelassen = Material nicht prüfen
 * @param includePublic auch öffentliche Übungen anderer durchsuchen (Standard: ja)
 */
public record PlanBRequest(
        @Min(value = 1, message = "Mindestens 1 Spieler")
        @Max(value = 40, message = "Höchstens 40 Spieler")
        int players,

        Topic topic,

        FieldSize field,

        @Valid
        @Size(max = 10, message = "Höchstens 10 Materialangaben")
        List<MaterialDto> materials,

        Boolean includePublic
) {

    @JsonIgnore
    @AssertTrue(message = "Jede Materialart darf nur einmal vorkommen")
    public boolean isMaterialTypesUnique() {
        if (materials == null) {
            return true;
        }
        Set<MaterialType> seen = new HashSet<>();
        return materials.stream().allMatch(m -> m == null || m.type() == null || seen.add(m.type()));
    }

    public Situation toSituation() {
        Map<MaterialType, Integer> available = null;
        if (materials != null) {
            available = new EnumMap<>(MaterialType.class);
            for (MaterialDto m : materials) {
                available.put(m.type(), m.quantity());
            }
        }
        return new Situation(players, topic, field, available);
    }

    public boolean searchPublic() {
        return includePublic == null || includePublic;
    }
}
