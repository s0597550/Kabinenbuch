package de.htw.kabinenbuch.library;

import java.util.Optional;

/**
 * Schnittstelle, über die die Übungsbibliothek Trainingsdialoge nachschlägt.
 * Implementiert wird sie von der Komponente „DFB-Wissen“ – so bleibt die Bibliothek
 * unabhängig von ihr (Abhängigkeitsumkehr, wie bei {@link RatingLookup}).
 */
public interface DialogLookup {

    Optional<DialogRef> find(Long id);
}
