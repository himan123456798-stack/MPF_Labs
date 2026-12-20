package sumdu.edu.ua.web.http;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.service.CatalogService;

@RestController
@RequestMapping({"/api/books", "/books"})
public class BooksApiController {

    private final CatalogService catalog;

    public BooksApiController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @PostMapping
    public ResponseEntity<Book> addBook(@RequestBody BookRequest request) {
        Book saved = catalog.add(request.title(), request.author(), request.pubYear());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    public record BookRequest(String title, String author, int pubYear) {
    }
}
