package sumdu.edu.ua.core.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UserService users;

    public AppUserDetailsService(UserService users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        try {
            var user = users.findByEmailOrThrow(email);
            return org.springframework.security.core.userdetails.User
                    .withUsername(user.email())
                    .password(user.password())
                    .roles(user.role())
                    .disabled(!user.verified())
                    .build();
        } catch (NoSuchElementException ex) {
            throw new UsernameNotFoundException("Користувача не знайдено", ex);
        }
    }
}
