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
public class CommentsController {

    private static final Logger log = LoggerFactory.getLogger(CommentsController.class);
    private final CommentService comments;

    public CommentsController(CommentService comments) {
        this.comments = comments;
    }

    @PostMapping({"/comments", "/api/comments"})
    public ResponseEntity<Comment> addComment(@RequestBody CommentRequest request) {
        Comment saved = create(request.bookId(), request.author(), request.text());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PostMapping(path = "/books/{bookId}", consumes = "application/x-www-form-urlencoded")
    public ResponseEntity<Void> legacyForm(@PathVariable long bookId,
                                           @RequestParam(required = false) String author,
                                           @RequestParam(required = false) String text,
                                           @RequestParam(name = "_method", required = false) String method,
                                           @RequestParam(required = false) Long commentId) {
        if ("delete".equalsIgnoreCase(method)) {
            if (commentId == null) {
                throw new IllegalArgumentException("Comment id required");
            }
            remove(bookId, commentId);
        } else {
            create(bookId, author, text);
        }
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create("/books/" + bookId)).build();
    }

    @DeleteMapping({"/comments/{id}", "/api/comments/{id}"})
    public ResponseEntity<Void> deleteComment(@PathVariable long id, @RequestParam long bookId) {
        remove(bookId, id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping({"/books/{bookId}", "/api/books/{bookId}"})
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
