package de.htw.kabinenbuch.demo;

import de.htw.kabinenbuch.community.Rating;
import de.htw.kabinenbuch.diagram.DiagramDto;
import de.htw.kabinenbuch.diagram.DiagramElement;
import de.htw.kabinenbuch.diagram.DiagramValidator;
import de.htw.kabinenbuch.diagram.ElementType;
import de.htw.kabinenbuch.library.AgeGroup;
import de.htw.kabinenbuch.library.Exercise;
import de.htw.kabinenbuch.library.FieldSize;
import de.htw.kabinenbuch.library.Folder;
import de.htw.kabinenbuch.library.Material;
import de.htw.kabinenbuch.library.MaterialType;
import de.htw.kabinenbuch.library.Topic;
import de.htw.kabinenbuch.library.Variant;
import de.htw.kabinenbuch.user.AdminPolicy;
import de.htw.kabinenbuch.user.AppUser;
import de.htw.kabinenbuch.user.UserRepository;
import de.htw.kabinenbuch.visibility.Visibility;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Legt beim Start Beispiel-Trainer, Ordner und öffentliche Übungen an, damit die Anwendung
 * bei der Präsentation nicht leer ist. Nur aktiv mit {@code kabinenbuch.demo-data=true}
 * (in docker-compose.yml gesetzt) und nur einmal: existiert der Demo-Nutzer schon, passiert nichts.
 *
 * <p>Anmeldung für die Vorführung: Benutzername {@value #DEMO_USER}, Passwort {@value #DEMO_PASSWORD}.</p>
 */
@ApplicationScoped
public class DemoDataLoader {

    public static final String DEMO_USER = "demo";
    public static final String DEMO_PASSWORD = "demo1234";

    private static final Logger LOG = Logger.getLogger(DemoDataLoader.class);

    @ConfigProperty(name = "kabinenbuch.demo-data", defaultValue = "false")
    boolean enabled;

    @Inject
    UserRepository users;

    @Inject
    DiagramValidator diagrams;

    @Inject
    AdminPolicy adminPolicy;

    void onStart(@Observes StartupEvent event) {
        if (enabled && load()) {
            LOG.infof("Demo-Daten angelegt – Anmeldung mit %s / %s", DEMO_USER, DEMO_PASSWORD);
        }
    }

    /**
     * Legt die Demo-Daten an.
     *
     * @return true, wenn angelegt wurde; false, wenn sie schon vorhanden waren
     */
    @Transactional
    public boolean load() {
        if (users.existsByUsername(DEMO_USER)) {
            return false;
        }
        AppUser demo = user(DEMO_USER, "Demo-Coach");
        AppUser mia = user("coach.mia", "Coach Mia");
        AppUser deniz = user("coach.deniz", "Coach Deniz");

        Folder passing = folder(mia, "Passspiel & Rondos", "Meine Lieblingsübungen rund ums Passen", Visibility.PUBLIC);
        Folder kids = folder(mia, "Kinderfußball U9–U11", "Spielerisch, viele Ballkontakte", Visibility.PUBLIC);
        Folder match = folder(deniz, "Wettkampfnah", "Spielformen mit Gegnerdruck", Visibility.PUBLIC);
        Folder prep = folder(demo, "Saisonvorbereitung", "Plan für die ersten Wochen", Visibility.PRIVATE);

        List<Exercise> all = new ArrayList<>();

        all.add(exercise(passing, "Passdreieck mit Abschluss", Topic.PASSSPIEL, AgeGroup.U13, 9, 12, FieldSize.HALB, 15,
                "Drei Gruppen stehen an den Hütchen eines Dreiecks. Pass, nachlaufen, nach drei Pässen Abschluss auf das "
                        + "Minitor. Auf saubere Ballmitnahme mit dem richtigen Fuß achten.",
                List.of(mat(MaterialType.HUETCHEN, 6), mat(MaterialType.BALL, 6), mat(MaterialType.MINITOR, 2)),
                List.of(new Variant(6, 8, FieldSize.VIERTEL, "Nur zwei Dreiecke, ein Trainer als Dauer-Anspieler")),
                d(c(25, 75), c(45, 30), c(65, 75), a(25, 75, "1"), a(45, 30, "2"), a(65, 75, "3"), b(28, 72),
                        pass(27, 72, 43, 34), pass(47, 34, 63, 72), run(25, 80, 43, 38), mg(92, 50),
                        pass(68, 72, 89, 52))));

        all.add(exercise(passing, "Rondo 4 gegen 2", Topic.PASSSPIEL, AgeGroup.ALLE, 6, 6, FieldSize.VIERTEL, 12,
                "Vier Spieler halten den Ball im Quadrat gegen zwei Jäger. Nach Ballgewinn wechselt der Spieler, "
                        + "der den Fehler gemacht hat, in die Mitte. Zwei Kontakte.",
                List.of(mat(MaterialType.HUETCHEN, 4), mat(MaterialType.BALL, 3), mat(MaterialType.LEIBCHEN, 2)),
                List.of(new Variant(7, 9, FieldSize.VIERTEL, "5 gegen 2 mit einem Joker in der Mitte")),
                d(c(30, 20), c(70, 20), c(30, 80), c(70, 80), a(50, 18), a(28, 50), a(72, 50), a(50, 82),
                        o(45, 45), o(56, 56), b(52, 22), pass(50, 22, 31, 48), pass(30, 52, 48, 79))));

        all.add(exercise(passing, "Ballkontrolle im Quadrat", Topic.BALLKONTROLLE, AgeGroup.U11, 8, 16, FieldSize.VIERTEL, 10,
                "Alle dribbeln frei im Quadrat. Auf Zuruf: Sohle stoppen, Richtungswechsel, Ball mit der Innenseite "
                        + "mitnehmen. Danach Passen in Paaren mit offener Ballannahme.",
                List.of(mat(MaterialType.HUETCHEN, 4), mat(MaterialType.BALL, 16)),
                List.of(),
                d(c(20, 15), c(80, 15), c(20, 85), c(80, 85), a(35, 35), a(60, 30), a(45, 60), a(70, 65), a(30, 72),
                        b(38, 37), b(62, 33), b(47, 63), run(45, 60, 58, 48), run(30, 72, 40, 82))));

        all.add(exercise(kids, "Dribbel-Parcours mit Hütchentoren", Topic.DRIBBLING, AgeGroup.U9, 6, 14, FieldSize.VIERTEL, 12,
                "Im Feld stehen viele kleine Hütchentore. Wer schafft in 60 Sekunden die meisten Tore durchdribbelt? "
                        + "Danach nur mit dem schwachen Fuß.",
                List.of(mat(MaterialType.HUETCHEN, 16), mat(MaterialType.BALL, 14)),
                List.of(new Variant(15, 20, FieldSize.HALB, "Zwei Felder nebeneinander, Teams gegeneinander")),
                d(c(20, 25), c(26, 25), c(50, 20), c(50, 28), c(75, 30), c(81, 30), c(30, 65), c(36, 65),
                        c(60, 70), c(60, 78), a(15, 50), b(18, 50), run(18, 48, 23, 28), a(70, 55), b(70, 52),
                        run(70, 52, 59, 72))));

        all.add(exercise(kids, "1 gegen 1 auf Minitore", Topic.ZWEIKAMPF, AgeGroup.U11, 4, 12, FieldSize.VIERTEL, 15,
                "Trainer spielt den Ball ins Feld, beide starten. Wer den Ball erobert, greift an. "
                        + "Tor zählt nur mit Dribbling durch das Minitor.",
                List.of(mat(MaterialType.MINITOR, 2), mat(MaterialType.BALL, 10), mat(MaterialType.LEIBCHEN, 6)),
                List.of(new Variant(13, 16, FieldSize.VIERTEL, "2 gegen 2 auf vier Minitore")),
                d(mg(8, 50), mg(92, 50), a(30, 85), o(70, 85), t(50, 92, "Trainer"), b(50, 55),
                        pass(50, 88, 50, 58), run(30, 82, 47, 58), run(70, 82, 53, 58))));

        all.add(exercise(kids, "Koordinationsleiter mit Sprint", Topic.AUFWAERMEN, AgeGroup.U11, 6, 16, FieldSize.VIERTEL, 10,
                "Zwei Gruppen laufen durch die Leiter (Skipping, Seitwärts, Ein-Zwei-Rein-Raus) und sprinten danach "
                        + "zum Hütchen. Wer zuerst da ist, bekommt einen Punkt.",
                List.of(mat(MaterialType.KOORDINATIONSLEITER, 2), mat(MaterialType.HUETCHEN, 4)),
                List.of(),
                d(t(30, 22, "Leiter"), t(30, 72, "Leiter"), a(12, 30), a(12, 64), c(80, 30), c(80, 64),
                        run(18, 30, 76, 30), run(18, 64, 76, 64))));

        all.add(exercise(match, "Umschalten 4 gegen 4 plus 2", Topic.UMSCHALTSPIEL, AgeGroup.U17, 10, 12, FieldSize.HALB, 20,
                "Zwei Teams spielen 4 gegen 4 mit zwei neutralen Spielern auf zwei Tore. Nach Ballgewinn hat das Team "
                        + "8 Sekunden für den Abschluss – sonst Ballbesitz für den Gegner.",
                List.of(mat(MaterialType.TOR, 2), mat(MaterialType.LEIBCHEN, 6), mat(MaterialType.BALL, 8)),
                List.of(new Variant(8, 9, FieldSize.HALB, "3 gegen 3 plus 2, Feld etwas kleiner")),
                d(g(5, 50), g(95, 50), a(30, 30), a(30, 70), a(55, 25), a(55, 70), o(45, 45), o(70, 40), o(70, 65),
                        o(80, 52), t(50, 10, "Joker"), b(46, 48), pass(45, 48, 56, 27), run(55, 70, 78, 75))));

        all.add(exercise(match, "Spielaufbau gegen Pressing 6 gegen 4", Topic.SPIELAUFBAU, AgeGroup.U19, 10, 12,
                FieldSize.HALB, 25,
                "Torwart und Abwehrkette bauen gegen vier Angreifer auf. Ziel: kontrolliert über die Mittellinie dribbeln "
                        + "oder ein Minitor treffen. Die Angreifer kontern auf das große Tor.",
                List.of(mat(MaterialType.TOR, 1), mat(MaterialType.MINITOR, 2), mat(MaterialType.LEIBCHEN, 4),
                        mat(MaterialType.BALL, 10)),
                List.of(),
                d(g(5, 50), a(10, 50, "TW"), a(25, 20), a(22, 42), a(22, 58), a(25, 80), a(45, 50), o(38, 30),
                        o(38, 70), o(55, 42), o(60, 62), mg(95, 25), mg(95, 75), b(12, 52), pass(12, 50, 23, 22),
                        pass(26, 22, 44, 47), run(25, 80, 60, 88))));

        all.add(exercise(match, "Abschlussspiel 7 gegen 7", Topic.SPIELFORM, AgeGroup.ALLE, 12, 16, FieldSize.GANZ, 20,
                "Freies Spiel auf zwei Tore. Sonderregel: Ein Tor nach Flanke zählt doppelt. Gut als Abschluss jeder "
                        + "Trainingseinheit.",
                List.of(mat(MaterialType.TOR, 2), mat(MaterialType.LEIBCHEN, 8), mat(MaterialType.BALL, 4)),
                List.of(new Variant(9, 11, FieldSize.HALB, "4 gegen 4 plus Torhüter auf dem halben Platz")),
                d(g(3, 50), g(97, 50), a(8, 50), a(25, 25), a(25, 75), a(40, 50), a(55, 20), a(60, 80), a(70, 50),
                        o(92, 50), o(78, 28), o(78, 72), o(62, 45), o(48, 28), o(45, 72), o(32, 50), b(56, 22),
                        pass(56, 22, 82, 12), pass(84, 14, 90, 46))));

        all.add(exercise(match, "Pressing-Auslöser 5 gegen 5", Topic.PRESSING, AgeGroup.SENIOREN, 10, 12, FieldSize.HALB, 20,
                "Auf Rückpass oder schlechte Ballannahme presst die ganze Mannschaft gemeinsam. Coaching-Wort „Jetzt!“. "
                        + "Ballgewinn in der gegnerischen Hälfte zählt einen Extrapunkt.",
                List.of(mat(MaterialType.TOR, 2), mat(MaterialType.LEIBCHEN, 5), mat(MaterialType.BALL, 6)),
                List.of(),
                d(g(5, 50), g(95, 50), o(15, 50), o(25, 30), o(25, 70), o(40, 50), a(45, 30), a(45, 70), a(35, 45),
                        b(26, 32), run(45, 30, 30, 32), run(35, 45, 30, 48), t(60, 15, "Jetzt!"))));

        all.add(exercise(prep, "Torabschluss nach Doppelpass", Topic.TORABSCHLUSS, AgeGroup.U15, 8, 14, FieldSize.HALB, 20,
                "Spieler passt auf den Wandspieler, startet in die Tiefe, bekommt den Ball zurück und schließt direkt ab. "
                        + "Beide Seiten abwechselnd.",
                List.of(mat(MaterialType.TOR, 1), mat(MaterialType.HUETCHEN, 4), mat(MaterialType.BALL, 12)),
                List.of(new Variant(5, 7, FieldSize.HALB, "Nur eine Seite, Trainer als Wandspieler")),
                d(g(95, 50), a(92, 50, "TW"), a(30, 35), a(55, 45, "W"), c(45, 25), b(32, 36), pass(33, 37, 52, 44),
                        run(30, 33, 68, 30), pass(57, 43, 68, 33), pass(70, 32, 91, 46)),
                Visibility.PUBLIC));

        all.add(exercise(prep, "Torwart: Flanken abfangen", Topic.TORWART, AgeGroup.U15, 2, 4, FieldSize.HALB, 15,
                "Flanken von beiden Seiten, der Torwart fängt am höchsten Punkt. Später mit einem Gegenspieler, "
                        + "der zum Kopfball geht.",
                List.of(mat(MaterialType.TOR, 1), mat(MaterialType.BALL, 10), mat(MaterialType.HUETCHEN, 2)),
                List.of(),
                d(g(95, 50), a(90, 50, "TW"), a(70, 10), a(70, 90), b(72, 12), pass(72, 12, 88, 44), o(80, 60)),
                Visibility.PUBLIC));

        all.add(exercise(prep, "Laufschule und Kondition", Topic.KONDITION, AgeGroup.U17, 6, 22, FieldSize.HALB, 20,
                "Privat: nur für mein Team. 4 × 4 Minuten Intervalllauf um das halbe Feld, 2 Minuten Pause.",
                List.of(mat(MaterialType.HUETCHEN, 8)), List.of(), null, Visibility.PRIVATE));

        // Einige Bewertungen, damit die Community-Funktionen etwas zeigen
        rate(all.get(0), demo, deniz);
        rate(all.get(1), demo, deniz);
        rate(all.get(6), demo, mia);
        rate(all.get(8), demo, mia);
        rate(all.get(3), deniz);
        rate(all.get(10), mia, deniz);
        return true;
    }

    // ---------- kleine Bausteine ----------

    private AppUser user(String username, String displayName) {
        AppUser u = new AppUser();
        u.username = username;
        u.displayName = displayName;
        u.passwordHash = BcryptUtil.bcryptHash(DEMO_PASSWORD);
        u.role = adminPolicy.roleFor(username);
        users.persist(u);
        return u;
    }

    private static Folder folder(AppUser owner, String name, String description, Visibility visibility) {
        Folder f = new Folder();
        f.owner = owner;
        f.name = name;
        f.description = description;
        f.visibility = visibility;
        f.persist();
        return f;
    }

    private Exercise exercise(Folder folder, String title, Topic topic, AgeGroup age, int min, int max, FieldSize field,
                              int minutes, String description, List<Material> materials, List<Variant> variants,
                              DiagramDto diagram) {
        // Übungen in öffentlichen Ordnern sind über den Ordner sichtbar
        return exercise(folder, title, topic, age, min, max, field, minutes, description, materials, variants, diagram,
                Visibility.PRIVATE);
    }

    private Exercise exercise(Folder folder, String title, Topic topic, AgeGroup age, int min, int max, FieldSize field,
                              int minutes, String description, List<Material> materials, List<Variant> variants,
                              DiagramDto diagram, Visibility visibility) {
        Exercise e = new Exercise();
        e.owner = folder.owner;
        e.folder = folder;
        e.title = title;
        e.topic = topic;
        e.ageGroup = age;
        e.minPlayers = min;
        e.maxPlayers = max;
        e.fieldSize = field;
        e.durationMinutes = minutes;
        e.description = description;
        e.materials = new ArrayList<>(materials);
        e.variants = new ArrayList<>(variants);
        e.diagramJson = diagrams.toJson(diagram);
        e.visibility = visibility;
        e.persist();
        return e;
    }

    private static void rate(Exercise exercise, AppUser... fans) {
        for (AppUser fan : fans) {
            Rating r = new Rating();
            r.user = fan;
            r.exercise = exercise;
            r.value = 1;
            r.persist();
        }
        exercise.likeCount = fans.length;
    }

    private static Material mat(MaterialType type, int quantity) {
        return new Material(type, quantity);
    }

    private static DiagramDto d(DiagramElement... elements) {
        return new DiagramDto(DiagramValidator.CURRENT_VERSION, List.of(elements));
    }

    private static DiagramElement el(ElementType type, double x, double y, String label) {
        return new DiagramElement(type, x, y, null, null, label);
    }

    private static DiagramElement a(double x, double y) {
        return el(ElementType.PLAYER_A, x, y, null);
    }

    private static DiagramElement a(double x, double y, String label) {
        return el(ElementType.PLAYER_A, x, y, label);
    }

    private static DiagramElement o(double x, double y) {
        return el(ElementType.PLAYER_B, x, y, null);
    }

    private static DiagramElement c(double x, double y) {
        return el(ElementType.CONE, x, y, null);
    }

    private static DiagramElement b(double x, double y) {
        return el(ElementType.BALL, x, y, null);
    }

    private static DiagramElement g(double x, double y) {
        return el(ElementType.GOAL, x, y, null);
    }

    private static DiagramElement mg(double x, double y) {
        return el(ElementType.MINIGOAL, x, y, null);
    }

    private static DiagramElement t(double x, double y, String label) {
        return el(ElementType.TEXT, x, y, label);
    }

    private static DiagramElement pass(double x, double y, double x2, double y2) {
        return new DiagramElement(ElementType.ARROW_PASS, x, y, x2, y2, null);
    }

    private static DiagramElement run(double x, double y, double x2, double y2) {
        return new DiagramElement(ElementType.ARROW_RUN, x, y, x2, y2, null);
    }
}
