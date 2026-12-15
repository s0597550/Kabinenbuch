package de.htw.kabinenbuch.library;

import com.fasterxml.jackson.annotation.JsonIgnore;
import de.htw.kabinenbuch.diagram.DiagramDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Eingabe zum Anlegen oder Ändern einer Übung. Alle Regeln werden serverseitig geprüft.
 */
public record ExerciseRequest(
        @NotNull(message = "Ordner fehlt")
        Long folderId,

        @NotBlank(message = "Titel fehlt")
        @Size(max = 100, message = "Titel darf höchstens 100 Zeichen lang sein")
        String title,

        @Size(max = 4000, message = "Beschreibung darf höchstens 4000 Zeichen lang sein")
        String description,

        @NotNull(message = "Thema fehlt")
        Topic topic,

        @NotNull(message = "Altersklasse fehlt")
        AgeGroup ageGroup,

        @Min(value = 1, message = "Mindestens 1 Spieler")
        @Max(value = 40, message = "Höchstens 40 Spieler")
        int minPlayers,

        @Min(value = 1, message = "Mindestens 1 Spieler")
        @Max(value = 40, message = "Höchstens 40 Spieler")
        int maxPlayers,

        @NotNull(message = "Platzgröße fehlt")
        FieldSize fieldSize,

        @Min(value = 1, message = "Dauer muss mindestens 1 Minute sein")
        @Max(value = 240, message = "Dauer darf höchstens 240 Minuten sein")
        Integer durationMinutes,

        @Valid
        @Size(max = 10, message = "Höchstens 10 Materialangaben")
        List<MaterialDto> materials,

        @Valid
        @Size(max = 10, message = "Höchstens 10 Varianten")
        List<VariantDto> variants,

        @Size(max = 5, message = "Höchstens 5 Video-Links")
        List<@Size(max = 500, message = "Link ist zu lang") String> mediaLinks,

        /** Spielfeldskizze aus dem Übungsersteller; null = keine Skizze. */
        @Valid
        DiagramDto diagram,

        /** Optional: passender DFB-Trainingsdialog; null = keiner. */
        Long trainingDialogId
) {

    @JsonIgnore
    @AssertTrue(message = "Minimale Spielerzahl darf nicht größer als die maximale sein")
    public boolean isPlayerRangeValid() {
        return minPlayers <= maxPlayers;
    }

    @JsonIgnore
    @AssertTrue(message = "Jede Materialart darf nur einmal vorkommen")
    public boolean isMaterialTypesUnique() {
        if (materials == null) {
            return true;
        }
        Set<MaterialType> seen = new HashSet<>();
        for (MaterialDto material : materials) {
            if (material != null && material.type() != null && !seen.add(material.type())) {
                return false;
            }
        }
        return true;
    }

    public List<MaterialDto> materialsOrEmpty() {
        return materials == null ? List.of() : materials;
    }

    public List<VariantDto> variantsOrEmpty() {
        return variants == null ? List.of() : variants;
    }

    public List<String> mediaLinksOrEmpty() {
        return mediaLinks == null ? List.of() : mediaLinks;
    }
}
