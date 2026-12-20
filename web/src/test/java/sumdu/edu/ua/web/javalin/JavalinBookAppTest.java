package sumdu.edu.ua.web.javalin;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import sumdu.edu.ua.web.JavalinBookApp;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JavalinBookAppTest {

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();

    @Test
    void catalogAndCommentRoutes() throws Exception {
        String previousUrl = System.getProperty("lab.db.url");
        System.setProperty("lab.db.url", "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        try {
            var app = JavalinBookApp.createApp().start(0);
            try {
                String base = "http://localhost:" + app.port();
                assertEquals(200, send(base, "GET", "/", null).statusCode());
                assertEquals(200, send(base, "GET", "/catalog.html", null).statusCode());

                var books = send(base, "GET", "/api/books?q=java&page=0&size=10", null);
                assertEquals(200, books.statusCode());
                var items = json.readTree(books.body()).get("items");
                assertEquals(1, items.size());
                long bookId = items.get(0).get("id").asLong();
                assertTrue(items.get(0).get("title").asText().contains("Java"));
                assertEquals(200, send(base, "GET", "/api/books/" + bookId, null).statusCode());
                var newBook = send(base, "POST", "/api/books",
                        """
                        {"title":"Test book","author":"Student","pubYear":2026}
                        """);
                assertEquals(201, newBook.statusCode());

                var created = send(base, "POST", "/api/comments",
                        """
                        {"bookId":%d,"author":"Student","text":"Interesting book"}
                        """.formatted(bookId));
                assertEquals(201, created.statusCode());
                long commentId = json.readTree(created.body()).get("id").asLong();
                var list = send(base, "GET", "/api/books/" + bookId + "/comments", null);
                assertEquals(200, list.statusCode());
                assertEquals(commentId, json.readTree(list.body()).get("items").get(0).get("id").asLong());

                var deleted = send(base, "DELETE", "/api/comments/" + commentId + "?bookId=" + bookId, null);
                assertEquals(204, deleted.statusCode());
                assertTrue(deleted.body().isEmpty());
                assertEquals(404, send(base, "DELETE", "/api/comments/" + commentId + "?bookId=" + bookId, null).statusCode());
                assertEquals(400, send(base, "GET", "/api/books/abc", null).statusCode());
                assertEquals(400, send(base, "GET", "/api/books?page=-1", null).statusCode());
                assertEquals(404, send(base, "GET", "/api/books/999999", null).statusCode());
                assertEquals(400, send(base, "POST", "/api/comments", "{invalid").statusCode());
            } finally {
                app.stop();
            }
        } finally {
            if (previousUrl == null) {
                System.clearProperty("lab.db.url");
            } else {
                System.setProperty("lab.db.url", previousUrl);
            }
        }
    }

    private HttpResponse<String> send(String base, String method, String path, String body) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create(base + path));
        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.header("Content-Type", "application/json");
            builder.method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }
}
