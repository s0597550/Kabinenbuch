package de.htw.kabinenbuch.knowledge;

import de.htw.kabinenbuch.search.PublicExerciseDto;

import java.util.List;

/**
 * Detailseite eines Trainingsdialogs mit den öffentlichen Übungen, die Trainer ihm zugeordnet haben.
 */
public record TrainingDialogDetailDto(TrainingDialogDto dialog, List<PublicExerciseDto> exercises) {
}
