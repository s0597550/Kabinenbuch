package de.htw.kabinenbuch.user;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import io.quarkus.security.jpa.Password;
import io.quarkus.security.jpa.Roles;
import io.quarkus.security.jpa.UserDefinition;
import io.quarkus.security.jpa.Username;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

/**
 * Ein registrierter Nutzer von Kabinenbuch.
 * Die Annotationen von quarkus-security-jpa sagen Quarkus, welche Spalten
 * Benutzername, Passwort-Hash (BCrypt) und Rolle enthalten.
 */
@Entity
@Table(name = "app_user")
@UserDefinition
public class AppUser extends PanacheEntityBase {

    public static final String ROLE_USER = "user";
    public static final String ROLE_ADMIN = "admin";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Username
    @Column(nullable = false, unique = true, length = 30)
    public String username;

    @Password
    @Column(name = "password_hash", nullable = false, length = 100)
    public String passwordHash;

    @Column(name = "display_name", nullable = false, length = 60)
    public String displayName;

    @Roles
    @Column(nullable = false, length = 20)
    public String role = ROLE_USER;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    public OffsetDateTime createdAt;

    /** Verein oder Ort, z. B. „Tennis Borussia Berlin“. */
    @Column(length = 80)
    public String club;

    /** Wen man trainiert, z. B. „U13 und Einzeltraining“. */
    @Column(length = 120)
    public String coaching;

    /** Freier Text über sich selbst. */
    @Column(length = 500)
    public String bio;

    /** Zeitpunkt des letzten Profilbild-Uploads (Millisekunden); null = kein Bild. */
    @Column(name = "avatar_version")
    public Long avatarVersion;

    /** Adresse des Profilbilds oder null. Die Version in der Adresse sorgt dafür, dass ein neues Bild sofort erscheint. */
    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    public String avatarUrl() {
        return avatarVersion == null ? null : "/api/coaches/" + id + "/avatar?v=" + avatarVersion;
    }
}
