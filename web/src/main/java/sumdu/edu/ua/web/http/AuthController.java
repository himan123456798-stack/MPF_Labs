package sumdu.edu.ua.web.http;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import sumdu.edu.ua.core.service.UserService;

@Controller
public class AuthController {

    private final UserService users;

    public AuthController(UserService users) {
        this.users = users;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registration() {
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String email, @RequestParam String password,
                           @RequestParam String nickname, Model model) {
        try {
            var user = users.register(email, password, nickname);
            if (user.verified()) {
                return "redirect:/login?registered";
            }
            model.addAttribute("message", "Перевірте пошту для підтвердження акаунта.");
            return "auth/result";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("email", email);
            model.addAttribute("nickname", nickname);
            return "auth/register";
        } catch (IllegalStateException ex) {
            model.addAttribute("error", "Не вдалося надіслати лист. Спробуйте ще раз пізніше.");
            model.addAttribute("email", email);
            model.addAttribute("nickname", nickname);
            return "auth/register";
        }
    }

    @GetMapping("/confirm")
    public String confirm(@RequestParam(required = false) String token, Model model) {
        model.addAttribute("message", users.verifyAccount(token)
                ? "Акаунт підтверджено. Тепер можна увійти."
                : "Недійсний токен підтвердження.");
        return "auth/result";
    }
}
