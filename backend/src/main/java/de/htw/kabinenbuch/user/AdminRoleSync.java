package de.htw.kabinenbuch.user;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

/**
 * Gleicht beim Start die Rollen bestehender Konten mit der Admin-Liste ab –
 * so wird auch ein schon vorhandenes Konto zum Admin (oder verliert die Rechte wieder).
 */
@ApplicationScoped
public class AdminRoleSync {

    private static final Logger LOG = Logger.getLogger(AdminRoleSync.class);

    @Inject
    UserRepository users;

    @Inject
    AdminPolicy policy;

    @Transactional
    void onStart(@Observes StartupEvent event) {
        users.listAll().forEach(u -> {
            String role = policy.roleFor(u.username);
            if (!role.equals(u.role)) {
                u.role = role;
                LOG.infof("Rolle von %s ist jetzt %s", u.username, role);
            }
        });
    }
}
