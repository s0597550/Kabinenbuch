package de.htw.kabinenbuch.visibility;

import de.htw.kabinenbuch.library.Exercise;
import de.htw.kabinenbuch.library.Folder;
import de.htw.kabinenbuch.user.AppUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Reiner Unit-Test der Sichtbarkeitsregel – ohne Datenbank und ohne Quarkus.
 */
class OwnerOrPublicPolicyTest {

    private final OwnerOrPublicPolicy policy = new OwnerOrPublicPolicy();

    private AppUser owner;
    private AppUser other;
    private Folder folder;
    private Exercise exercise;

    private static AppUser user(long id) {
        AppUser user = new AppUser();
        user.id = id;
        return user;
    }

    @BeforeEach
    void setUp() {
        owner = user(1);
        other = user(2);
        folder = new Folder();
        folder.owner = owner;
        folder.visibility = Visibility.PRIVATE;
        exercise = new Exercise();
        exercise.owner = owner;
        exercise.folder = folder;
        exercise.visibility = Visibility.PRIVATE;
    }

    @Test
    void besitzerSiehtUndBearbeitetPrivateInhalte() {
        assertTrue(policy.canView(owner, folder));
        assertTrue(policy.canView(owner, exercise));
        assertTrue(policy.canEdit(owner, folder));
        assertTrue(policy.canEdit(owner, exercise));
    }

    @Test
    void andereSehenPrivateInhalteNicht() {
        assertFalse(policy.canView(other, folder));
        assertFalse(policy.canView(other, exercise));
        assertFalse(policy.canView(null, exercise));
    }

    @Test
    void oeffentlicheUebungIstFuerAlleSichtbar() {
        exercise.visibility = Visibility.PUBLIC;
        assertTrue(policy.canView(other, exercise));
        assertTrue(policy.canView(null, exercise));
        assertFalse(policy.canView(other, folder), "Ordner bleibt privat");
    }

    @Test
    void oeffentlicherOrdnerMachtSeineUebungenSichtbar() {
        folder.visibility = Visibility.PUBLIC;
        assertTrue(policy.canView(other, folder));
        assertTrue(policy.canView(other, exercise));
    }

    @Test
    void nurDerBesitzerDarfBearbeitenAuchWennOeffentlich() {
        folder.visibility = Visibility.PUBLIC;
        exercise.visibility = Visibility.PUBLIC;
        assertFalse(policy.canEdit(other, folder));
        assertFalse(policy.canEdit(other, exercise));
        assertFalse(policy.canEdit(null, exercise));
    }
}
