package sumdu.edu.ua.web.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.port.VerificationMailPort;

import java.time.Clock;
import java.time.Duration;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class MailService implements VerificationMailPort {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);
    private static final String RESEND_API_URL = "https://api.resend.com/emails";

    private final EmailTemplateProcessor templateProcessor;
    private final RestTemplate restTemplate;
    private final Clock clock;
    private final boolean notificationsEnabled;
    private final String baseUrl;
    private final String adminEmail;
    private final String apiKey;
    private final String fromAddress;
    private final String logoUrl;

    @Autowired
    public MailService(EmailTemplateProcessor templateProcessor, RestTemplateBuilder builder,
                       Clock clock,
                       @Value("${app.mail.enabled:false}") boolean notificationsEnabled,
                       @Value("${app.base-url:http://localhost:8080}") String baseUrl,
                       @Value("${app.mail.admin:}") String adminEmail,
                       @Value("${mail.resend.api-key:}") String apiKey,
                       @Value("${mail.resend.from:Book App <onboarding@resend.dev>}") String fromAddress,
                       @Value("${app.mail.logo-url}") String logoUrl) {
        this(templateProcessor, builder.setConnectTimeout(Duration.ofSeconds(5))
                        .setReadTimeout(Duration.ofSeconds(10)).build(), clock,
                notificationsEnabled, baseUrl, adminEmail, apiKey, fromAddress, logoUrl);
    }

    MailService(EmailTemplateProcessor templateProcessor, RestTemplate restTemplate,
                Clock clock, boolean notificationsEnabled, String baseUrl,
                String adminEmail, String apiKey, String fromAddress, String logoUrl) {
        this.templateProcessor = templateProcessor;
        this.restTemplate = restTemplate;
        this.clock = clock;
        this.notificationsEnabled = notificationsEnabled;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.adminEmail = adminEmail;
        this.apiKey = apiKey;
        this.fromAddress = fromAddress;
        this.logoUrl = logoUrl;
    }

    @Override
    public void sendVerificationEmail(String email, String token) {
        String html = templateProcessor.processTemplate("verify.ftl", Map.of(
                "confirmUrl", baseUrl + "/confirm?token=" + token,
                "email", email,
                "logoUrl", logoUrl));
        sendHtml(email, "Підтвердження акаунту", html);
    }

    public void sendNewBookEmail(Book book) {
        if (!notificationsEnabled || adminEmail.isBlank()) {
            return;
        }
        // A notification failure must not undo an already saved book.
        try {
            String html = templateProcessor.processTemplate("new_book.ftl", Map.of(
                    "id", book.id(),
                    "title", book.title(),
                    "author", book.author(),
                    "year", book.pubYear(),
                    "added", Date.from(clock.instant()),
                    "comments", List.of(),
                    "logoUrl", logoUrl,
                    "baseUrl", baseUrl));
            sendHtml(adminEmail, "Нова книга в каталозі", html);
        } catch (RuntimeException ex) {
            log.warn("New book notification could not be sent");
        }
    }

    private void sendHtml(String to, String subject, String html) {
        if (apiKey.isBlank()) {
            throw new IllegalStateException("Resend API key is not configured");
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        Map<String, Object> body = Map.of(
                "from", fromAddress, "to", List.of(to), "subject", subject, "html", html);
        try {
            var response = restTemplate.postForEntity(
                    RESEND_API_URL, new HttpEntity<>(body, headers), String.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new IllegalStateException("Resend rejected the email");
            }
            log.info("Email accepted by Resend: {}", subject);
        } catch (RuntimeException ex) {
            log.warn("Resend request failed: {}", ex.getClass().getSimpleName());
            throw new IllegalStateException("Cannot send email", ex);
        }
    }
}
