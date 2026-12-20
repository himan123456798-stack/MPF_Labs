package sumdu.edu.ua.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import sumdu.edu.ua.persistence.jdbc.DbInit;

import java.time.Clock;

@Configuration
public class Beans {

    @PostConstruct
    public void initializeDatabase() {
        DbInit.init();
    }

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
