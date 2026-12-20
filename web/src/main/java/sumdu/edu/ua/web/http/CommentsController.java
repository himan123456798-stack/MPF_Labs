package sumdu.edu.ua.web.http;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;

@Controller
@RequestMapping("/comments")
public class CommentsController {

    private static final Logger log = LoggerFactory.getLogger(CommentsController.class);

    private final CommentService comments;
    private final CatalogService catalog;

    public CommentsController(CommentService comments, CatalogService catalog) {
        this.comments = comments;
        this.catalog = catalog;
    }

    @GetMapping
    public String list(@RequestParam long bookId,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        var result = comments.list(bookId, new PageRequest(page, 20, "id"));
        model.addAttribute("book", catalog.get(bookId));
        model.addAttribute("comments", result.items());
        model.addAttribute("page", page);
        model.addAttribute("size", result.request().size());
        model.addAttribute("total", result.total());
        model.addAttribute("hasNext", (page + 1L) * result.request().size() < result.total());
        return "book-comments";
    }

    @GetMapping("/error")
    public String error() {
        return "error/comment";
    }

    @PostMapping
    public String add(@RequestParam long bookId,
                      java.security.Principal principal,
                      @RequestParam String text) {
        var saved = comments.add(bookId, principal.getName(), text);
        log.info("Created comment id={} bookId={}", saved.id(), bookId);
        return "redirect:/comments?bookId=" + bookId;
    }

    @PostMapping("/delete")
    public String delete(@RequestParam long bookId,
                         @RequestParam long commentId,
                         @RequestParam(required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdAt) {
        comments.delete(bookId, commentId, createdAt);
        log.info("Deleted comment id={} bookId={}", commentId, bookId);
        return "redirect:/comments?bookId=" + bookId;
    }
}
