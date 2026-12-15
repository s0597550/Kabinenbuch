package de.htw.kabinenbuch.profile;

import de.htw.kabinenbuch.common.BadRequestException;
import de.htw.kabinenbuch.common.NotFoundException;
import de.htw.kabinenbuch.search.DiscoverFilter;
import de.htw.kabinenbuch.search.DiscoverPage;
import de.htw.kabinenbuch.search.PublicExerciseDto;
import de.htw.kabinenbuch.search.SearchService;
import de.htw.kabinenbuch.user.AppUser;
import de.htw.kabinenbuch.user.CurrentUser;
import de.htw.kabinenbuch.user.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

/**
 * Fachlogik der Komponente „Profil“: eigene Angaben ändern, Profilbild verwalten,
 * öffentliche Trainerseite zusammenstellen.
 */
@ApplicationScoped
public class ProfileService {

    /** Maximale Größe eines Profilbilds. Das Frontend verkleinert Bilder vorher auf 256 × 256 Pixel. */
    public static final int MAX_AVATAR_BYTES = 300 * 1024;
    /** Höchstens so viele Übungen zeigt die Profilseite. */
    static final int MAX_EXERCISES_ON_PROFILE = 50;

    private static final Map<String, byte[]> MAGIC_BYTES = Map.of(
            "image/jpeg", new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF},
            "image/png", new byte[] {(byte) 0x89, 'P', 'N', 'G'},
            "image/webp", new byte[] {'R', 'I', 'F', 'F'});

    @Inject
    CurrentUser currentUser;

    @Inject
    UserRepository users;

    @Inject
    SearchService searchService;

    public ProfileDto mine() {
        return ProfileDto.from(currentUser.get());
    }

    @Transactional
    public ProfileDto update(ProfileRequest request) {
        AppUser me = users.findById(currentUser.get().id);
        me.displayName = request.displayName().trim();
        me.club = blankToNull(request.club());
        me.coaching = blankToNull(request.coaching());
        me.bio = blankToNull(request.bio());
        return ProfileDto.from(me);
    }

    /**
     * Speichert ein neues Profilbild. Geprüft werden Größe und der tatsächliche Dateiinhalt
     * (nicht nur die Angabe des Browsers), damit nur echte Bilder gespeichert werden.
     */
    @Transactional
    public ProfileDto saveAvatar(String contentType, byte[] data) {
        String type = contentType == null ? "" : contentType.split(";")[0].trim().toLowerCase();
        if (data == null || data.length == 0) {
            throw new BadRequestException("Kein Bild übertragen");
        }
        if (data.length > MAX_AVATAR_BYTES) {
            throw new BadRequestException("Das Bild ist zu groß (höchstens 300 KB)");
        }
        byte[] magic = MAGIC_BYTES.get(type);
        if (magic == null || !startsWith(data, magic)) {
            throw new BadRequestException("Nur JPG-, PNG- oder WebP-Bilder sind erlaubt");
        }
        AppUser me = users.findById(currentUser.get().id);
        UserAvatar avatar = UserAvatar.<UserAvatar>findByIdOptional(me.id).orElseGet(() -> {
            UserAvatar a = new UserAvatar();
            a.userId = me.id;
            return a;
        });
        avatar.contentType = type;
        avatar.data = data;
        avatar.persist();
        me.avatarVersion = System.currentTimeMillis();
        return ProfileDto.from(me);
    }

    @Transactional
    public ProfileDto deleteAvatar() {
        AppUser me = users.findById(currentUser.get().id);
        UserAvatar.deleteById(me.id);
        me.avatarVersion = null;
        return ProfileDto.from(me);
    }

    public Optional<UserAvatar> avatarOf(Long userId) {
        return UserAvatar.findByIdOptional(userId);
    }

    /** Öffentliche Profilseite eines Trainers. */
    public CoachProfileDto coach(Long id) {
        AppUser coach = users.findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Trainer nicht gefunden"));
        DiscoverPage page = searchService.discover(DiscoverFilter.byOwner(id), 0, MAX_EXERCISES_ON_PROFILE);
        long likes = page.items().stream().mapToLong(PublicExerciseDto::likeCount).sum();
        return new CoachProfileDto(coach.id, coach.displayName, coach.club, coach.coaching, coach.bio,
                coach.avatarUrl(), coach.createdAt, page.total(), likes, page.items());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static boolean startsWith(byte[] data, byte[] prefix) {
        return data.length >= prefix.length && Arrays.equals(data, 0, prefix.length, prefix, 0, prefix.length);
    }
}
