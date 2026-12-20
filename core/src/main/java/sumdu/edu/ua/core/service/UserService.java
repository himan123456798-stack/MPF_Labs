package sumdu.edu.ua.core.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.port.UserRepositoryPort;
import sumdu.edu.ua.core.port.VerificationMailPort;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepositoryPort repository;
    private final PasswordEncoder encoder;
    private final VerificationMailPort mail;
    private final boolean requireVerification;

    public UserService(UserRepositoryPort repository, PasswordEncoder encoder,
                       VerificationMailPort mail,
                       @Value("${app.auth.require-verification:false}") boolean requireVerification) {
        this.repository = repository;
        this.encoder = encoder;
        this.mail = mail;
        this.requireVerification = requireVerification;
    }

    public User findById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid user id");
        }
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    public User findByEmailOrThrow(String email) {
        return repository.findByEmail(normalize(email))
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    public User findByNickname(String nickname) {
        return repository.findByNickname(nickname)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    @Transactional
    public User register(String email, String password, String nickname) {
        String normalized = normalize(email);
        if (!normalized.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") || normalized.length() > 128) {
            throw new IllegalArgumentException("Некоректний email");
        }
        validatePassword(password);
        String display = CatalogService.validate(nickname, 64);
        if (repository.findByEmail(normalized).isPresent()) {
            throw new IllegalArgumentException("Користувач з таким email вже існує");
        }
        String token = requireVerification ? UUID.randomUUID().toString() : null;
        User saved = repository.save(new User(0, normalized, encoder.encode(password),
                display, "USER", !requireVerification, token));
        if (requireVerification) {
            mail.sendVerificationEmail(normalized, token);
        }
        return saved;
    }

    @Transactional
    public boolean verifyAccount(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        var user = repository.findByVerificationToken(token);
        if (user.isEmpty()) {
            return false;
        }
        User u = user.get();
        repository.save(new User(u.id(), u.email(), u.password(), u.nickname(),
                u.role(), true, null));
        return true;
    }

    @Transactional
    public void createAdmin(String email, String password) {
        String normalized = normalize(email);
        validatePassword(password);
        var existing = repository.findByEmail(normalized);
        if (existing.isPresent()) {
            if (!"ADMIN".equals(existing.get().role())) {
                throw new IllegalStateException("Admin email already belongs to a non-admin user");
            }
            return;
        }
        repository.save(new User(0, normalized, encoder.encode(password),
                "Administrator", "ADMIN", true, null));
    }

    private static String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private static void validatePassword(String password) {
        if (password == null || password.length() < 6
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Пароль має містити щонайменше 6 символів та не більше 72 байтів");
        }
    }
}
