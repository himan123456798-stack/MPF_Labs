package sumdu.edu.ua.web.http;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;

import java.util.Map;

@RestController
@RequestMapping("/api/books")
public class BooksApiController {

    private final CatalogService catalog;
    private final CommentService comments;
    private final int defaultPageSize;

    public BooksApiController(CatalogService catalog, CommentService comments,
                              @Value("${catalog.default-page-size}") int defaultPageSize) {
        this.catalog = catalog;
        this.comments = comments;
        this.defaultPageSize = defaultPageSize;
    }

    @GetMapping
    public Page<Book> getBooks(@RequestParam(required = false) String q,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(required = false) Integer size,
                               @RequestParam(defaultValue = "id") String sort) {
        return catalog.search(q, pageRequest(page, size, sort));
    }

    @GetMapping("/{id}")
    public Map<String, Object> getBook(@PathVariable long id,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(required = false) Integer size,
                                       @RequestParam(defaultValue = "id") String sort) {
        return Map.of("book", catalog.get(id),
                "comments", comments.list(id, pageRequest(page, size, sort)));
    }

    private PageRequest pageRequest(int page, Integer size, String sort) {
        return new PageRequest(page, size == null ? defaultPageSize : size, sort);
    }

    @PostMapping
    public ResponseEntity<Book> addBook(@RequestBody BookRequest request) {
        Book saved = catalog.add(request.title(), request.author(), request.pubYear());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public Book updateBook(@PathVariable long id, @RequestBody BookRequest request) {
        return catalog.update(id, request.title(), request.author(), request.pubYear());
    }

    @DeleteMapping(path = "/{id}", params = "!commentId")
    public ResponseEntity<Void> deleteBook(@PathVariable long id) {
        catalog.delete(id);
        return ResponseEntity.noContent().build();
    }

    public record BookRequest(String title, String author, int pubYear) {
    }
}
