package de.htw.kabinenbuch.library;

import de.htw.kabinenbuch.media.MediaLink;
import de.htw.kabinenbuch.user.AppUser;
import de.htw.kabinenbuch.visibility.Visibility;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Eine Trainingsübung mit ihren Rahmenbedingungen (Spielerzahl, Platz, Material)
 * und Varianten für andere Spielerzahlen.
 */
@Entity
@Table(name = "exercise")
public class Exercise extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    public AppUser owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "folder_id", nullable = false)
    public Folder folder;

    @Column(nullable = false, length = 100)
    public String title;

    @Column(columnDefinition = "TEXT")
    public String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public Topic topic;

    @Enumerated(EnumType.STRING)
    @Column(name = "age_group", nullable = false, length = 10)
    public AgeGroup ageGroup;

    @Column(name = "min_players", nullable = false)
    public int minPlayers;

    @Column(name = "max_players", nullable = false)
    public int maxPlayers;

    @Enumerated(EnumType.STRING)
    @Column(name = "field_size", nullable = false, length = 10)
    public FieldSize fieldSize;

    @Column(name = "duration_minutes")
    public Integer durationMinutes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    public Visibility visibility = Visibility.PRIVATE;

    @Column(name = "diagram_json", columnDefinition = "TEXT")
    public String diagramJson;

    /** Optional: DFB-Trainingsdialog, zu dem die Übung passt (nur die ID – lose Kopplung zur Komponente „DFB-Wissen“). */
    @Column(name = "training_dialog_id")
    public Long trainingDialogId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "based_on_id")
    public Exercise basedOn;

    /** Anzahl Daumen hoch / runter und Übernahmen – von der Community-Komponente gepflegt. */
    @Column(name = "like_count", nullable = false)
    public int likeCount;

    @Column(name = "dislike_count", nullable = false)
    public int dislikeCount;

    @Column(name = "copy_count", nullable = false)
    public int copyCount;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "exercise_material", joinColumns = @JoinColumn(name = "exercise_id"))
    public List<Material> materials = new ArrayList<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "exercise_variant", joinColumns = @JoinColumn(name = "exercise_id"))
    @OrderColumn(name = "position")
    public List<Variant> variants = new ArrayList<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "exercise_media_link", joinColumns = @JoinColumn(name = "exercise_id"))
    @OrderColumn(name = "position")
    public List<MediaLink> mediaLinks = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    public OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    public OffsetDateTime updatedAt;
}
