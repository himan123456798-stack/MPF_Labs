package sumdu.edu.ua.web.javalin;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;

import java.util.Map;

public class BooksController {

    private static final Logger log = LoggerFactory.getLogger(BooksController.class);
    private final CatalogService catalog;
    private final CommentService comments;

    public BooksController(CatalogService catalog, CommentService comments) {
        this.catalog = catalog;
        this.comments = comments;
    }

    public void registerRoutes(Javalin app) {
        app.get("/api/books", this::getBooks);
        app.get("/api/books/{id}", this::getBook);
        app.post("/api/books", this::addBook);
        app.get("/api/books/{id}/comments", this::getComments);
        app.post("/api/comments", this::addComment);
        app.delete("/api/comments/{id}", this::deleteComment);
        app.delete("/api/books/{id}/comments/{commentId}", this::deleteBookComment);
        app.delete("/api/books/{id}", this::deleteLegacyComment);
    }

    private void getBooks(Context ctx) {
        ctx.json(catalog.search(ctx.queryParam("q"), page(ctx)));
    }

    private void getBook(Context ctx) {
        long id = pathId(ctx, "id");
        ctx.json(Map.of("book", catalog.get(id), "comments", comments.list(id, page(ctx))));
    }

    private void addBook(Context ctx) {
        var request = body(ctx, BookRequest.class);
        var book = catalog.add(request.title(), request.author(), request.pubYear());
        ctx.status(201).json(book);
    }

    private void getComments(Context ctx) {
        ctx.json(comments.list(pathId(ctx, "id"), page(ctx)));
    }

    private void addComment(Context ctx) {
        var request = body(ctx, CommentRequest.class);
        var comment = comments.add(request.bookId(), request.author(), request.text());
        log.info("Created comment id={} bookId={}", comment.id(), comment.bookId());
        ctx.status(201).json(comment);
    }

    private void deleteComment(Context ctx) {
        delete(ctx, queryId(ctx, "bookId"), pathId(ctx, "id"));
    }

    private void deleteBookComment(Context ctx) {
        delete(ctx, pathId(ctx, "id"), pathId(ctx, "commentId"));
    }

    // Preserve the DELETE contract from the servlet implementation in Lab 2.
    private void deleteLegacyComment(Context ctx) {
        delete(ctx, pathId(ctx, "id"), queryId(ctx, "commentId"));
    }

    private void delete(Context ctx, long bookId, long commentId) {
        comments.delete(bookId, commentId);
        log.info("Deleted comment id={} bookId={}", commentId, bookId);
        ctx.status(204);
    }

    private static PageRequest page(Context ctx) {
        return new PageRequest(
                Integer.parseInt(param(ctx, "page", "0")),
                Integer.parseInt(param(ctx, "size", "10")),
                param(ctx, "sort", "id")
        );
    }

    private static String param(Context ctx, String name, String fallback) {
        String value = ctx.queryParam(name);
        return value == null ? fallback : value;
    }

    private static long pathId(Context ctx, String name) {
        return Long.parseLong(ctx.pathParam(name));
    }

    private static long queryId(Context ctx, String name) {
        String value = ctx.queryParam(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing parameter: " + name);
        }
        return Long.parseLong(value);
    }

    private static <T> T body(Context ctx, Class<T> type) {
        try {
            T request = ctx.bodyAsClass(type);

            if (request == null) {
                throw new IllegalArgumentException("Request body is required");
            }

            return request;
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid JSON body", exception);
        }
    }

    public record BookRequest(String title, String author, int pubYear) {
    }

    public record CommentRequest(long bookId, String author, String text) {
    }
}
