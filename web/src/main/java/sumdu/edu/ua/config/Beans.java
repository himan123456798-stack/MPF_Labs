package sumdu.edu.ua.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.persistence.jdbc.DbInit;
import sumdu.edu.ua.persistence.jdbc.JdbcBookRepository;
import sumdu.edu.ua.persistence.jdbc.JdbcCommentRepository;

import java.time.Clock;

public class Beans implements ServletContextListener {

    public record Services(CatalogService catalog, CommentService comments) {
    }

    public static Services createServices() {
        DbInit.init();
        var catalog = new CatalogService(new JdbcBookRepository());
        var comments = new CommentService(new JdbcCommentRepository(), catalog, Clock.systemUTC());
        return new Services(catalog, comments);
    }

    @Override
    public void contextInitialized(ServletContextEvent event) {
        var services = createServices();
        event.getServletContext().setAttribute("catalog", services.catalog());
        event.getServletContext().setAttribute("comments", services.comments());
    }
}
