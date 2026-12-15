package de.htw.kabinenbuch.knowledge;

import de.htw.kabinenbuch.library.Topic;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * Trainingsdialog für die Liste und die Detailseite.
 *
 * @param keyPoints     Kernideen als Liste (gespeichert eine pro Zeile)
 * @param exerciseCount Anzahl öffentlicher Übungen, die diesem Dialog zugeordnet sind
 */
public record TrainingDialogDto(
        Long id,
        int number,
        String title,
        LocalDate heldOn,
        String period,
        String summary,
        List<String> keyPoints,
        Topic topic,
        String audience,
        String sourceUrl,
        long exerciseCount
) {

    public static TrainingDialogDto from(TrainingDialog d, long exerciseCount) {
        List<String> points = d.keyPoints == null ? List.of()
                : Arrays.stream(d.keyPoints.split("\\R")).map(String::strip).filter(s -> !s.isEmpty()).toList();
        return new TrainingDialogDto(d.id, d.number, d.title, d.heldOn, d.period, d.summary, points, d.topic,
                d.audience, d.sourceUrl, exerciseCount);
    }
}
