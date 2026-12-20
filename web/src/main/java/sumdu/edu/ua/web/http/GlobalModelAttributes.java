package sumdu.edu.ua.web.http;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import sumdu.edu.ua.core.service.UserService;

import java.security.Principal;

@ControllerAdvice
public class GlobalModelAttributes {

    private final UserService users;

    public GlobalModelAttributes(UserService users) {
        this.users = users;
    }

    @ModelAttribute("currentUserNickname")
    public String currentUserNickname(Principal principal) {
        return principal == null ? null : users.findByEmailOrThrow(principal.getName()).nickname();
    }
}
