package de.htw.kabinenbuch.profile;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Profilbild eines Nutzers. Liegt in einer eigenen Tabelle, damit die Bilddaten
 * nicht bei jeder Anmeldung mit dem Nutzer geladen werden.
 */
@Entity
@Table(name = "user_avatar")
public class UserAvatar extends PanacheEntityBase {

    @Id
    @Column(name = "user_id")
    public Long userId;

    @Column(name = "content_type", nullable = false, length = 20)
    public String contentType;

    @Column(name = "data", nullable = false)
    public byte[] data;
}
