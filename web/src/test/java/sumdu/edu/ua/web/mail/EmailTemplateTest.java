package sumdu.edu.ua.web.mail;

import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSenderImpl;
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
    void sendsMimeMessageWithoutConnectingToSmtp() throws Exception {
        var sender = new CapturingSender();
        var service = new MailService(sender, processor,
                Clock.fixed(Instant.parse("2026-12-20T12:00:00Z"), ZoneOffset.UTC),
                true, "sender@example.com", "recipient@example.com",
                "https://example.com/logo.png", "http://localhost:8080");

        service.sendNewBookEmail(new Book(1, "Book", "Author", 1995));

        assertNotNull(sender.message);
        assertEquals("Нова книга в каталозі", sender.message.getSubject());
        assertEquals("recipient@example.com", sender.message.getAllRecipients()[0].toString());
        assertEquals("sender@example.com", sender.message.getFrom()[0].toString());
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

    private static class CapturingSender extends JavaMailSenderImpl {

        private MimeMessage message;

        @Override
        public void send(MimeMessage mimeMessage) {
            this.message = mimeMessage;
        }
    }
}
