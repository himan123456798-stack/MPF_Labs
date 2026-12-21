package sumdu.edu.ua.web.mail;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;
import sumdu.edu.ua.config.EmailFreemarkerConfig;
import sumdu.edu.ua.core.domain.Book;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EmailTemplateTest {

    private final EmailTemplateProcessor processor = new EmailTemplateProcessor(
            new EmailFreemarkerConfig().emailFreemarkerConfiguration());

    @Test
    void rendersRareBookWithEscapedContentAndComments() {
        String html = render(1999);
        assertTrue(html.contains("Раритетне видання!"));
        assertTrue(html.contains("A &amp; B"));
        assertTrue(html.contains("&lt;comment&gt;"));
        assertTrue(html.contains("BookApp © 2026"));
        assertTrue(html.contains("2026-12-20"));
        assertTrue(html.contains("https://example.com/logo.png"));
        assertTrue(html.contains("bookId=1234"));
    }

    @Test
    void modernBookHasNoRareLabel() {
        assertFalse(render(2000).contains("Раритетне видання!"));
    }

    @Test
    void sendsNewBookThroughResendWithoutNetwork() {
        RestTemplate rest = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(rest).build();
        server.expect(requestTo("https://api.resend.com/emails"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer test-key"))
                .andExpect(jsonPath("$.from").value("sender@example.com"))
                .andExpect(jsonPath("$.to[0]").value("recipient@example.com"))
                .andExpect(jsonPath("$.subject").value("Нова книга в каталозі"))
                .andExpect(jsonPath("$.html").value(org.hamcrest.Matchers.containsString("bookId=1")))
                .andRespond(withSuccess("{\"id\":\"test\"}", MediaType.APPLICATION_JSON));
        service(rest).sendNewBookEmail(new Book(1, "Book", "Author", 1995));
        server.verify();
    }

    @Test
    void verificationEmailContainsPublicConfirmationLink() {
        RestTemplate rest = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(rest).build();
        server.expect(requestTo("https://api.resend.com/emails"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.to[0]").value("reader@example.com"))
                .andExpect(jsonPath("$.html").value(org.hamcrest.Matchers.containsString(
                        "https://example.com/confirm?token=sample-token")))
                .andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
        service(rest).sendVerificationEmail("reader@example.com", "sample-token");
        server.verify();
    }

    @Test
    void verificationFailureIsNotSilentlyIgnored() {
        RestTemplate rest = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(rest).build();
        server.expect(requestTo("https://api.resend.com/emails"))
                .andRespond(withServerError());
        assertThrows(IllegalStateException.class,
                () -> service(rest).sendVerificationEmail("reader@example.com", "sample-token"));
        server.verify();
    }

    private MailService service(RestTemplate rest) {
        return new MailService(processor, rest,
                Clock.fixed(Instant.parse("2026-12-20T12:00:00Z"), ZoneOffset.UTC),
                true, "https://example.com", "recipient@example.com", "test-key",
                "sender@example.com", "https://example.com/logo.png");
    }

    private String render(int year) {
        return processor.processTemplate("new_book.ftl", Map.of(
                "id", 1234,
                "title", "A & B",
                "author", "Author",
                "year", year,
                "added", Date.from(Instant.parse("2026-12-20T12:00:00Z")),
                "comments", List.of("<comment>"),
                "logoUrl", "https://example.com/logo.png",
                "baseUrl", "http://localhost:8080"));
    }
}
