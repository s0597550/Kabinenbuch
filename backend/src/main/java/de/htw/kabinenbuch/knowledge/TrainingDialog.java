package de.htw.kabinenbuch.knowledge;

import de.htw.kabinenbuch.library.Topic;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * Ein DFB-Trainingsdialog – gespeichert wird eine eigene Zusammenfassung mit Link zur offiziellen Quelle,
 * nicht die Broschüre des DFB selbst.
 */
@Entity
@Table(name = "training_dialog")
public class TrainingDialog extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    /** Laufende Nummer des DFB, z. B. 9 für den 9. Trainingsdialog. */
    @Column(nullable = false, unique = true)
    public int number;

    @Column(nullable = false, length = 150)
    public String title;

    /** Genaues Datum, falls bekannt. */
    @Column(name = "held_on")
    public LocalDate heldOn;

    /** Zeitraum, wenn das genaue Datum nicht bekannt ist, z. B. „Herbst 2025“. */
    @Column(length = 40)
    public String period;

    @Column(nullable = false, length = 2000)
    public String summary;

    /** Kernideen, eine pro Zeile. */
    @Column(name = "key_points", length = 2000)
    public String keyPoints;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    public Topic topic;

    /** Zielgruppe, z. B. „Kinder- und Jugendtrainer“. */
    @Column(length = 80)
    public String audience;

    @Column(name = "source_url", length = 500)
    public String sourceUrl;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    public OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    public OffsetDateTime updatedAt;
}
