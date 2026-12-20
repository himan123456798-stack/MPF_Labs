package sumdu.edu.ua.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.stereotype.Component;

@Component
public class SecurityAudit {

    private static final Logger log = LoggerFactory.getLogger(SecurityAudit.class);

    @EventListener
    public void login(AuthenticationSuccessEvent event) {
        log.info("Authentication succeeded for {}", event.getAuthentication().getName());
    }

    @EventListener
    public void logout(LogoutSuccessEvent event) {
        log.info("Logout succeeded for {}", event.getAuthentication().getName());
    }
}
