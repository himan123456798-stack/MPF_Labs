package sumdu.edu.ua.web.mail;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import sumdu.edu.ua.core.domain.Book;

import java.time.Clock;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MailService implements sumdu.edu.ua.core.port.VerificationMailPort {

    private static final Logger log = LoggerFactory.getLogger(MailService.class);

    private final JavaMailSender mailSender;
    private final EmailTemplateProcessor templateProcessor;
    private final Clock clock;
    private final boolean enabled;
    private final String senderEmail;
    private final String adminEmail;
    private final String logoUrl;
    private final String baseUrl;

    public MailService(JavaMailSender mailSender,
                       EmailTemplateProcessor templateProcessor,
                       Clock clock,
                       @Value("${app.mail.enabled}") boolean enabled,
                       @Value("${spring.mail.username}") String senderEmail,
                       @Value("${app.mail.admin}") String adminEmail,
                       @Value("${app.mail.logo-url}") String logoUrl,
                       @Value("${app.mail.base-url}") String baseUrl) {
        this.mailSender = mailSender;
        this.templateProcessor = templateProcessor;
        this.clock = clock;
        this.enabled = enabled;
        this.senderEmail = senderEmail;
        this.adminEmail = adminEmail;
        this.logoUrl = logoUrl;
        this.baseUrl = baseUrl;
    }

    public void sendNewBookEmail(Book book) {
        Map<String, Object> model = new HashMap<>();
        model.put("id", book.id());
        model.put("title", book.title());
        model.put("author", book.author());
        model.put("year", book.pubYear());
        model.put("added", Date.from(clock.instant()));
        model.put("comments", List.of());
        model.put("logoUrl", logoUrl);
        model.put("baseUrl", baseUrl);

        String html = templateProcessor.processTemplate("new_book.ftl", model);
        if (!enabled) {
            log.info("Email sending disabled; HTML rendered for book {}", book.id());
            return;
        }
        sendHtml(adminEmail, "Нова книга в каталозі", html);
    }

    @Override
    public void sendVerificationEmail(String email, String token) {
        if (!enabled) {
            throw new IllegalStateException("Enable MAIL_ENABLED for account verification");
        }
        String link = baseUrl + "/confirm?token=" + token;
        sendHtml(email, "Підтвердження акаунта",
                "<p>Для підтвердження акаунта відкрийте посилання:</p><a href=\""
                        + link + "\">Підтвердити акаунт</a>");
    }

    public void sendHtml(String to, String subject, String html) {
        if (senderEmail.isBlank() || to.isBlank()) {
            throw new IllegalStateException("Configure MAIL_USERNAME and MAIL_ADMIN first");
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(senderEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);

            mailSender.send(message);
            log.info("Email sent to {} with subject '{}'", to, subject);
        } catch (MessagingException | MailException e) {
            log.error("Failed to send email to {}", to, e);
            throw new IllegalStateException("Cannot send email", e);
        }
    }
}
