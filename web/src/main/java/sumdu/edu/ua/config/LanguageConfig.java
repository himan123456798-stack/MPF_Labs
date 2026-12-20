package sumdu.edu.ua.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import java.time.Duration;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;

@Configuration
public class LanguageConfig implements WebMvcConfigurer {

    private static final Locale UKRAINIAN = Locale.forLanguageTag("uk");
    private static final Set<String> SUPPORTED = Set.of("uk", "en", "fr");

    @Bean
    public LocaleResolver localeResolver() {
        var resolver = new CookieLocaleResolver("lang");
        resolver.setCookieMaxAge(Duration.ofDays(30));
        resolver.setDefaultLocaleFunction(request -> {
            if (request.getHeader("Accept-Language") != null) {
                for (Locale locale : Collections.list(request.getLocales())) {
                    if (SUPPORTED.contains(locale.getLanguage())) {
                        return Locale.forLanguageTag(locale.getLanguage());
                    }
                }
            }
            return UKRAINIAN;
        });
        return resolver;
    }

    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        var interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        interceptor.setIgnoreInvalidLocale(true);
        return interceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
    }
}
