package de.htw.kabinenbuch.knowledge;

import de.htw.kabinenbuch.library.DialogLookup;
import de.htw.kabinenbuch.library.DialogRef;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

/**
 * Stellt der Übungsbibliothek die Trainingsdialoge zur Verfügung (Implementierung von {@link DialogLookup}).
 */
@ApplicationScoped
public class KnowledgeDialogLookup implements DialogLookup {

    @Override
    public Optional<DialogRef> find(Long id) {
        return TrainingDialog.<TrainingDialog>findByIdOptional(id)
                .map(d -> new DialogRef(d.id, d.number, d.title));
    }
}
