package sumdu.edu.ua.persistence.adapter;

import org.springframework.stereotype.Repository;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.port.UserRepositoryPort;
import sumdu.edu.ua.persistence.entity.UserEntity;
import sumdu.edu.ua.persistence.repository.UserRepository;

import java.util.NoSuchElementException;
import java.util.Optional;

@Repository
public class JpaUserRepositoryAdapter implements UserRepositoryPort {

    private final UserRepository repository;

    public JpaUserRepositoryAdapter(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<User> findById(long id) {
        return repository.findById(id).map(JpaUserRepositoryAdapter::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmail(email).map(JpaUserRepositoryAdapter::toDomain);
    }

    @Override
    public Optional<User> findByNickname(String nickname) {
        return repository.findFirstByNicknameOrderByIdAsc(nickname)
                .map(JpaUserRepositoryAdapter::toDomain);
    }

    @Override
    public Optional<User> findByVerificationToken(String token) {
        return repository.findByVerificationToken(token).map(JpaUserRepositoryAdapter::toDomain);
    }

    @Override
    public User save(User user) {
        UserEntity entity = user.id() == 0 ? new UserEntity(user.email())
                : repository.findById(user.id()).orElseThrow(NoSuchElementException::new);
        entity.setEmail(user.email());
        entity.setPassword(user.password());
        entity.setNickname(user.nickname());
        entity.setRole(user.role());
        entity.setVerified(user.verified());
        entity.setVerificationToken(user.verificationToken());
        return toDomain(repository.save(entity));
    }

    private static User toDomain(UserEntity user) {
        return new User(user.getId(), user.getEmail(), user.getPassword(), user.getNickname(),
                user.getRole(), user.isVerified(), user.getVerificationToken());
    }
}
