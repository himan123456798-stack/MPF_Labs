package sumdu.edu.ua.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;

import java.time.Clock;

@Configuration
public class ServiceConfig {

    @Bean
    public CommentService commentService(CommentRepositoryPort repo, CatalogService catalog, Clock clock) {
        return new CommentService(repo, catalog, clock);
    }
}
