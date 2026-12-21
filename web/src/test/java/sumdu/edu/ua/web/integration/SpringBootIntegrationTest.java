package sumdu.edu.ua.web.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import sumdu.edu.ua.core.service.UserService;
import sumdu.edu.ua.web.AppInit;

import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class SpringBootIntegrationTest {

    private static final String ADMIN = "admin@example.com";
    private static final String USER = "reader@example.com";
    private static final String PASSWORD = "Test-password-123";
    private final ObjectMapper json = new ObjectMapper();
    private final HttpClient guest = HttpClient.newHttpClient();

    @Test
    void contextAndHttpContracts() throws Exception {
        try (var context = new SpringApplicationBuilder(AppInit.class).run(
                "--server.port=0", "--lab.db.url=jdbc:h2:mem:lab9_" + UUID.randomUUID(),
                "--app.mail.enabled=false", "--app.auth.require-verification=false",
                "--app.auth.admin-email=" + ADMIN, "--app.auth.admin-password=" + PASSWORD)) {
            assertEquals(5, context.getBean(Flyway.class).info().applied().length);
            String base = "http://localhost:" + ((ServletWebServerApplicationContext) context)
                    .getWebServer().getPort();
            assertEquals(200, get(guest, base + "/actuator/health").statusCode());
            assertEquals("UP", json.readTree(get(guest, base + "/actuator/health").body()).path("status").asText());
            assertEquals(302, get(guest, base + "/books").statusCode());
            assertEquals(401, get(guest, base + "/api/books").statusCode());
            assertEquals(200, get(guest, base + "/css/catalog.css").statusCode());

            HttpClient reader = browser();
            var registration = get(reader, base + "/register");
            assertEquals(200, registration.statusCode());
            assertEquals(302, postForm(reader, base + "/register", csrf(registration.body()),
                    "email=reader%40example.com&password=" + PASSWORD + "&nickname=Reader").statusCode());
            var account = context.getBean(UserService.class).findByEmailOrThrow(USER);
            assertEquals("USER", account.role());
            assertTrue(account.verified());
            assertNotEquals(PASSWORD, account.password());
            assertTrue(context.getBean(PasswordEncoder.class).matches(PASSWORD, account.password()));
            login(reader, base, USER);
            var readerBooks = get(reader, base + "/books");
            assertEquals(200, readerBooks.statusCode());
            assertFalse(readerBooks.body().contains("Видалити книгу"));
            assertFalse(readerBooks.body().contains("/books/add"));
            assertEquals(403, get(reader, base + "/actuator/metrics").statusCode());
            assertEquals(403, get(reader, base + "/books/add").statusCode());
            assertEquals(403, postForm(reader, base + "/books", csrf(readerBooks.body()),
                    "title=Forbidden&author=Reader&pubYear=2024").statusCode());
            assertEquals(403, api(base + "/api/books", USER, "GET", null).statusCode());
            assertEquals(200, get(reader, base + "/comments?bookId=1").statusCode());
            assertEquals(302, postForm(reader, base + "/logout", csrf(readerBooks.body()), "").statusCode());
            assertEquals(302, get(reader, base + "/books").statusCode());

            HttpClient admin = browser();
            login(admin, base, ADMIN);
            assertEquals(200, get(admin, base + "/actuator/metrics").statusCode());
            var adminBooks = get(admin, base + "/books");
            assertEquals(200, adminBooks.statusCode());
            assertTrue(adminBooks.body().contains("Видалити книгу"));
            assertTrue(adminBooks.body().contains("/books/add"));
            assertEquals(200, get(admin, base + "/books/add").statusCode());
            assertEquals(200, api(base + "/api/books", ADMIN, "GET", null).statusCode());
            var created = api(base + "/api/books", ADMIN, "POST",
                    "{\"title\":\"Spring Security\",\"author\":\"Student\",\"pubYear\":2024}");
            assertEquals(201, created.statusCode());
            long id = json.readTree(created.body()).path("id").asLong();
            assertTrue(id > 0);
            assertEquals(200, get(admin, base + "/books/" + id + "/edit").statusCode());
            var update = api(base + "/api/books/" + id, ADMIN, "PUT",
                    "{\"title\":\"Updated\",\"author\":\"Student\",\"pubYear\":2025}");
            assertEquals(200, update.statusCode());
            assertEquals("Updated", json.readTree(update.body()).path("title").asText());
            var comment = api(base + "/api/comments", ADMIN, "POST",
                    "{\"bookId\":" + id + ",\"author\":\"Spoofed\",\"text\":\"A comment\"}");
            assertEquals(201, comment.statusCode());
            assertEquals("Administrator", json.readTree(comment.body()).path("author").asText());
            long userId = json.readTree(comment.body()).path("userId").asLong();
            assertTrue(get(admin, base + "/users/" + userId + "/comments").body().contains("A comment"));
            assertTrue(get(admin, base + "/user/student").body().contains("Useful examples of clean code."));
            assertEquals(204, api(base + "/api/books/" + id, ADMIN, "DELETE", null).statusCode());
            assertEquals(404, api(base + "/api/books/" + id, ADMIN, "GET", null).statusCode());
            assertFalse(get(admin, base + "/users/" + userId + "/comments").body().contains("A comment"));
            assertEquals(400, api(base + "/api/books?size=0", ADMIN, "GET", null).statusCode());
        }
    }

    private static HttpClient browser() {
        return HttpClient.newBuilder().cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL)).build();
    }

    private static void login(HttpClient client, String base, String email) throws Exception {
        var page = get(client, base + "/login");
        assertEquals(200, page.statusCode());
        var response = postForm(client, base + "/login", csrf(page.body()),
                "email=" + email.replace("@", "%40") + "&password=" + PASSWORD);
        assertEquals(302, response.statusCode());
        assertTrue(response.headers().firstValue("Location").orElseThrow().endsWith("/books"));
    }

    private static String csrf(String html) {
        var matcher = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"").matcher(html);
        assertTrue(matcher.find(), "Missing CSRF token");
        return matcher.group(1);
    }

    private static HttpResponse<String> get(HttpClient client, String url) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create(url)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private static HttpResponse<String> postForm(HttpClient client, String url, String token,
                                                 String data) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("_csrf=" + token + "&" + data)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> api(String url, String email, String method, String body) throws Exception {
        String credentials = Base64.getEncoder().encodeToString(
                (email + ":" + PASSWORD).getBytes(StandardCharsets.UTF_8));
        var request = HttpRequest.newBuilder(URI.create(url)).header("Authorization", "Basic " + credentials)
                .header("Content-Type", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body)).build();
        return guest.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
