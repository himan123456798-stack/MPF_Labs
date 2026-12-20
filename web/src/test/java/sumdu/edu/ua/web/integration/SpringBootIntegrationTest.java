package sumdu.edu.ua.web.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.flywaydb.core.Flyway;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.web.servlet.DispatcherServlet;
import sumdu.edu.ua.config.WebConfig;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.AppInit;
import sumdu.edu.ua.web.StartupDiagnostics;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SpringBootIntegrationTest {

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper json = new ObjectMapper();

    @Test
    void contextAndHttpContracts() throws Exception {
        String previousUrl = System.getProperty("lab.db.url");
        System.setProperty("lab.db.url", "jdbc:h2:mem:lab8_" + UUID.randomUUID()
                + ";DB_CLOSE_DELAY=-1");

        try (var context = new SpringApplicationBuilder(AppInit.class)
                .run("--server.port=0", "--catalog.default-page-size=7",
                        "--app.mail.enabled=false")) {
            assertEquals(3, context.getBean(Flyway.class).info().applied().length);
            assertNotNull(context.getBean(CatalogRepositoryPort.class));
            assertNotNull(context.getBean(CommentRepositoryPort.class));
            assertNotNull(context.getBean(CatalogService.class));
            assertNotNull(context.getBean(CommentService.class));
            assertNotNull(context.getBean(StartupDiagnostics.class));
            assertEquals(ZoneOffset.UTC, context.getBean(Clock.class).getZone());
            assertEquals("7", context.getEnvironment().getProperty("catalog.default-page-size"));

            assertNotNull(context.getBean(DispatcherServlet.class));
            assertNotNull(context.getBean(WebConfig.class));

            int port = ((ServletWebServerApplicationContext) context).getWebServer().getPort();
            String base = "http://localhost:" + port;

            var books = get(base + "/books");
            assertEquals(200, books.statusCode());
            assertTrue(books.headers().firstValue("Content-Type").orElse("").contains("text/html"));
            assertTrue(books.body().contains("Clean Code"));
            assertTrue(books.body().contains("Каталог книг"));
            assertTrue(get(base + "/books?lang=en").body().contains("Books catalog"));
            assertTrue(get(base + "/books?lang=fr").body().contains("Catalogue des livres"));
            assertTrue(get(base + "/books?q=nonexistent_lab6_book").body().contains("Немає книг"));
            var form = get(base + "/books/add");
            assertEquals(200, form.statusCode());
            assertTrue(form.body().contains("name=\"pubYear\""));
            assertEquals(200, get(base + "/books/new").statusCode());

            var list = get(base + "/api/books");
            assertEquals(200, list.statusCode());
            JsonNode page = json.readTree(list.body());
            assertEquals(2, page.path("total").asInt());
            assertEquals(7, page.path("request").path("size").asInt());

            var create = post(base + "/api/books", "application/json",
                    "{\"title\":\"Spring Boot\",\"author\":\"Lab 4\",\"pubYear\":2024}");
            assertEquals(201, create.statusCode());
            long bookId = json.readTree(create.body()).path("id").asLong();
            assertTrue(bookId > 0);

            var detail = get(base + "/api/books/" + bookId);
            assertEquals(200, detail.statusCode());
            assertEquals("Spring Boot", json.readTree(detail.body()).path("book").path("title").asText());

            var comment = post(base + "/api/comments", "application/json",
                    "{\"bookId\":" + bookId + ",\"author\":\"Student\",\"text\":\"Spring works\"}");
            assertEquals(201, comment.statusCode());
            assertEquals("Spring works", json.readTree(comment.body()).path("text").asText());
            JsonNode comments = json.readTree(get(base + "/api/books/" + bookId).body())
                    .path("comments").path("items");
            assertEquals(1, comments.size());
            assertEquals("Spring works", comments.get(0).path("text").asText());
            long commentId = comments.get(0).path("id").asLong();
            long userId = comments.get(0).path("userId").asLong();
            assertTrue(userId > 0);
            var userView = get(base + "/users/" + userId + "/comments");
            assertEquals(200, userView.statusCode());
            assertTrue(userView.body().contains("Spring works"));
            assertTrue(get(base + "/user/Student").body().contains("Spring works"));
            var seeded = get(base + "/user/student");
            assertTrue(seeded.body().contains("Useful examples of clean code."));
            assertTrue(seeded.body().contains("A practical Java reference."));
            assertFalse(seeded.body().contains("Spring works"));
            assertTrue(get(base + "/user/reader").body().contains("Немає коментарів"));
            assertEquals(404, get(base + "/users/999999/comments").statusCode());

            var deletion = client.send(HttpRequest.newBuilder(URI.create(base + "/api/books/"
                            + bookId + "?commentId=" + commentId)).DELETE().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(204, deletion.statusCode());
            assertEquals(0, json.readTree(get(base + "/api/books/" + bookId).body())
                    .path("comments").path("total").asInt());

            var formCreate = post(base + "/books", "application/x-www-form-urlencoded",
                    "title=Thymeleaf+Guide&author=Student&pubYear=2025");
            assertEquals(302, formCreate.statusCode());
            assertTrue(get(base + "/books").body().contains("Thymeleaf Guide"));
            var invalidForm = post(base + "/books", "application/x-www-form-urlencoded",
                    "title=&author=&pubYear=0");
            assertEquals(200, invalidForm.statusCode());
            assertTrue(invalidForm.body().contains("Перевірте назву"));
            var commentForm = post(base + "/comments", "application/x-www-form-urlencoded",
                    "bookId=" + bookId + "&author=Student&text=Thymeleaf+comment");
            assertEquals(302, commentForm.statusCode());
            var commentsView = get(base + "/comments?bookId=" + bookId);
            assertEquals(200, commentsView.statusCode());
            assertTrue(commentsView.body().contains("Thymeleaf comment"));
            assertTrue(commentsView.body().contains("/users/" + userId + "/comments"));
            assertTrue(get(base + "/users/" + userId + "/comments").body().contains("Thymeleaf comment"));
            long formCommentId = json.readTree(get(base + "/api/books/" + bookId).body())
                    .path("comments").path("items").get(0).path("id").asLong();
            assertEquals(302, post(base + "/comments/delete", "application/x-www-form-urlencoded",
                    "bookId=" + bookId + "&commentId=" + formCommentId).statusCode());
            assertTrue(get(base + "/comments?bookId=" + bookId).body().contains("Немає коментарів"));
            var englishHeader = client.send(HttpRequest.newBuilder(URI.create(base + "/books"))
                            .header("Accept-Language", "en-US").GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertTrue(englishHeader.body().contains("Books catalog"));
            var cookie = get(base + "/books?lang=en").headers().firstValue("Set-Cookie").orElseThrow();
            var englishCookie = client.send(HttpRequest.newBuilder(URI.create(base + "/books/add"))
                            .header("Cookie", cookie.split(";", 2)[0]).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            assertTrue(englishCookie.body().contains("Add a book"));

            var updated = client.send(HttpRequest.newBuilder(URI.create(base + "/api/books/" + bookId))
                            .header("Content-Type", "application/json")
                            .PUT(HttpRequest.BodyPublishers.ofString(
                                    "{\"title\":\"Updated book\",\"author\":\"Student\",\"pubYear\":2026}"))
                            .build(), HttpResponse.BodyHandlers.ofString());
            assertEquals(200, updated.statusCode());
            assertEquals("Updated book", json.readTree(updated.body()).path("title").asText());
            assertEquals(201, post(base + "/api/comments", "application/json",
                    "{\"bookId\":" + bookId + ",\"author\":\"Student\",\"text\":\"Cascade test\"}").statusCode());
            assertEquals(204, client.send(HttpRequest.newBuilder(URI.create(base + "/api/books/" + bookId))
                    .DELETE().build(), HttpResponse.BodyHandlers.ofString()).statusCode());
            assertEquals(404, get(base + "/api/books/" + bookId).statusCode());
            assertFalse(get(base + "/users/" + userId + "/comments").body().contains("Cascade test"));

            assertEquals(400, get(base + "/api/books?size=0").statusCode());
            assertEquals(404, get(base + "/books/999999").statusCode());
            assertEquals(400, get(base + "/books/abc").statusCode());
            assertEquals(400, post(base + "/api/comments", "application/json",
                    "{\"bookId\":1,\"author\":\"\",\"text\":\"\"}").statusCode());
            assertEquals(400, post(base + "/api/comments", "application/json", "{").statusCode());
            assertEquals(400, post(base + "/api/books", "application/json",
                    "{\"title\":\"\",\"author\":\"A\",\"pubYear\":0}").statusCode());
        } finally {
            if (previousUrl == null) {
                System.clearProperty("lab.db.url");
            } else {
                System.setProperty("lab.db.url", previousUrl);
            }
        }
    }

    private HttpResponse<String> get(String url) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create(url)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String url, String contentType, String body) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create(url))
                        .header("Content-Type", contentType)
                        .POST(HttpRequest.BodyPublishers.ofString(body)).build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
