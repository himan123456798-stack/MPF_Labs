package sumdu.edu.ua.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.error.ErrorFilter;
import sumdu.edu.ua.web.http.BooksServlet;

@Configuration
public class ServletConfig {

    @Bean
    public ServletRegistrationBean<BooksServlet> booksServlet(
            CatalogService catalog,
            CommentService comments,
            @Value("${catalog.default-page-size}") int defaultPageSize) {
        BooksServlet servlet = new BooksServlet(catalog, comments, defaultPageSize);
        return new ServletRegistrationBean<>(servlet, "/books/*", "/api/books/*");
    }

    @Bean
    public FilterRegistrationBean<ErrorFilter> errorFilter() {
        FilterRegistrationBean<ErrorFilter> registration =
                new FilterRegistrationBean<>(new ErrorFilter());
        registration.addUrlPatterns("/*");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }
}
