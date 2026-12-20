package sumdu.edu.ua.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.service.CatalogService;

import java.time.Clock;

@Component
public class StartupDiagnostics implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(StartupDiagnostics.class);

    // Field injection is shown explicitly for Lab 4.
    @Autowired
    private CatalogService catalog;

    @Autowired
    private Clock clock;

    @Value("${spring.application.name}")
    private String applicationName;

    @Override
    public void run(ApplicationArguments args) {
        long total = catalog.search(null, new PageRequest(0, 1, "id")).total();
        log.info("{}: Spring beans initialized; books={}; clock={}",
                applicationName, total, clock.getZone());
    }
}
