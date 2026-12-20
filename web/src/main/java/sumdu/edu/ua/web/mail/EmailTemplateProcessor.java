package sumdu.edu.ua.web.mail;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Map;

@Component
public class EmailTemplateProcessor {

    private final Configuration cfg;

    public EmailTemplateProcessor(
            @Qualifier("emailFreemarkerConfiguration") Configuration cfg) {
        this.cfg = cfg;
    }

    public String processTemplate(String templateName, Map<String, Object> model) {
        try (StringWriter writer = new StringWriter()) {
            Template template = cfg.getTemplate(templateName);
            template.process(model, writer);
            return writer.toString();
        } catch (IOException | TemplateException e) {
            throw new IllegalStateException("Cannot render email template " + templateName, e);
        }
    }
}
