package sumdu.edu.ua.core.port;

import sumdu.edu.ua.core.domain.User;
import java.util.Optional;

public interface UserRepositoryPort {

    Optional<User> findById(long id);

    Optional<User> findByEmail(String email);

    Optional<User> findByNickname(String nickname);

    Optional<User> findByVerificationToken(String token);

    User save(User user);
}
