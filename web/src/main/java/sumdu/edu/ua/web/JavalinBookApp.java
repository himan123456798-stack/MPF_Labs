package sumdu.edu.ua.web;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.javalin.Javalin;
import io.javalin.json.JavalinJackson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sumdu.edu.ua.config.Beans;
import sumdu.edu.ua.web.javalin.BooksController;

import java.util.Map;
import java.util.NoSuchElementException;

public class JavalinBookApp {

    private static final Logger log = LoggerFactory.getLogger(JavalinBookApp.class);

    public static void main(String[] args) {
        createApp().start(8080);
    }

    public static Javalin createApp() {
        var services = Beans.createServices();
        var app = Javalin.create(config -> {
            config.staticFiles.add("/public");
            config.jsonMapper(new JavalinJackson().updateMapper(mapper -> {
                mapper.registerModule(new JavaTimeModule());
                mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            }));
        });

        app.before(ctx -> log.info("{} {}", ctx.method(), ctx.path()));

        app.exception(Exception.class, (exception, ctx) -> {
            int status;
            if (exception instanceof IllegalArgumentException) {
                status = 400;
            } else if (exception instanceof NoSuchElementException) {
                status = 404;
            } else if (exception instanceof IllegalStateException) {
                status = 409;
            } else {
                status = 500;
            }

            if (status == 500) {
                log.error("Request processing error", exception);
            } else {
                log.warn("{} {} status={} {}", ctx.method(), ctx.path(), status, exception.getMessage());
            }

            String message = status == 500 ? "Internal server error" : String.valueOf(exception.getMessage());
            ctx.status(status).json(Map.of("status", status, "message", message));
        });

        app.get("/", ctx -> ctx.result("Book catalogue"));
        app.get("/books", ctx -> ctx.redirect("/catalog.html"));
        app.get("/books/{id}", ctx -> ctx.redirect("/catalog.html?bookId=" +
                Long.parseLong(ctx.pathParam("id"))));

        new BooksController(services.catalog(), services.comments()).registerRoutes(app);
        return app;
    }
}
