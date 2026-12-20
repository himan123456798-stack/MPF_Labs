package sumdu.edu.ua.web.http;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import sumdu.edu.ua.core.domain.User;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.core.service.UserService;

@Controller
public class UserController {

    private final UserService users;
    private final CommentService comments;

    public UserController(UserService users, CommentService comments) {
        this.users = users;
        this.comments = comments;
    }

    @GetMapping("/users/{id}/comments")
    public String userComments(@PathVariable long id, Model model) {
        return render(users.findById(id), model);
    }

    @GetMapping("/user/{name}")
    public String userCommentsByName(@PathVariable String name, Model model) {
        return render(users.findByUsername(name), model);
    }

    private String render(User user, Model model) {
        model.addAttribute("username", user.username());
        model.addAttribute("comments", comments.getCommentsByUser(user.id()));
        return "user-comments";
    }
}
