package sumdu.edu.ua.web.http;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.service.CommentService;

import java.net.URI;

@RestController
public class CommentsApiController {

    private static final Logger log = LoggerFactory.getLogger(CommentsApiController.class);
    private final CommentService comments;

    public CommentsApiController(CommentService comments) {
        this.comments = comments;
    }

    @PostMapping("/api/comments")
    public ResponseEntity<Comment> addComment(@RequestBody CommentRequest request,
                                               java.security.Principal principal) {
        Comment saved = create(request.bookId(), principal.getName(), request.text());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PostMapping(path = "/books/{bookId}", consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<Void> legacyForm(@PathVariable long bookId,
                                           java.security.Principal principal,
                                           @RequestParam(required = false) String text,
                                           @RequestParam(name = "_method", required = false) String method,
                                           @RequestParam(required = false) Long commentId) {
        if ("delete".equalsIgnoreCase(method)) {
            if (commentId == null) {
                throw new IllegalArgumentException("Comment id required");
            }
            remove(bookId, commentId);
        } else {
            create(bookId, principal.getName(), text);
        }
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create("/books/" + bookId)).build();
    }

    @DeleteMapping("/api/comments/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable long id, @RequestParam long bookId) {
        remove(bookId, id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping(path = "/api/books/{bookId}", params = "commentId")
    public ResponseEntity<Void> deleteLegacy(@PathVariable long bookId, @RequestParam long commentId) {
        remove(bookId, commentId);
        return ResponseEntity.noContent().build();
    }

    private Comment create(long bookId, String author, String text) {
        Comment saved = comments.add(bookId, author, text);
        log.info("Created comment id={} bookId={}", saved.id(), bookId);
        return saved;
    }

    private void remove(long bookId, long id) {
        comments.delete(bookId, id);
        log.info("Deleted comment id={} bookId={}", id, bookId);
    }

    public record CommentRequest(long bookId, String author, String text) {
    }
}
