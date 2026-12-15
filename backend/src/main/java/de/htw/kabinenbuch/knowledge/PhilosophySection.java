package de.htw.kabinenbuch.knowledge;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Ein Abschnitt der Seite „Spielphilosophie“ (eigene Zusammenfassung mit Quelle).
 */
@Entity
@Table(name = "philosophy_section")
public class PhilosophySection extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    /** Reihenfolge auf der Seite (aufsteigend). */
    @Column(nullable = false)
    public int position;

    @Column(nullable = false, length = 120)
    public String title;

    @Column(nullable = false, length = 4000)
    public String body;

    @Column(name = "source_url", length = 500)
    public String sourceUrl;
}
