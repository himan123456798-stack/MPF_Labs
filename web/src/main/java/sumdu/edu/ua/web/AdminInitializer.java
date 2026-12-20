package sumdu.edu.ua.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import sumdu.edu.ua.core.service.UserService;

@Component
public class AdminInitializer implements ApplicationRunner {

    private final UserService users;
    private final String email;
    private final String password;

    public AdminInitializer(UserService users,
                            @Value("${app.auth.admin-email}") String email,
                            @Value("${app.auth.admin-password}") String password) {
        this.users = users;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!password.isBlank()) {
            users.createAdmin(email, password);
        }
    }
}
