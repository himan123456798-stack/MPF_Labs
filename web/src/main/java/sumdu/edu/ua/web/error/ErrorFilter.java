package sumdu.edu.ua.web.error;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.*;

public class ErrorFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(ErrorFilter.class);

    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        var req = (HttpServletRequest) request;
        var res = (HttpServletResponse) response;
        req.setCharacterEncoding("UTF-8");
        res.setCharacterEncoding("UTF-8");
        try {
            chain.doFilter(req, res);
        } catch (Exception e) {
            if (res.isCommitted()) throw new ServletException(e);
            int code = e instanceof IllegalArgumentException ? 400
                    : e instanceof NoSuchElementException ? 404
                    : e instanceof IllegalStateException ? 409 : 500;
            if (code == 500) log.error("{} {} status={}", req.getMethod(), req.getRequestURI(), code, e);
            else log.warn("{} {} status={} {}", req.getMethod(), req.getRequestURI(), code, e.getMessage());
            res.reset();
            res.setStatus(code);
            res.setContentType("application/json;charset=UTF-8");
            new ObjectMapper().writeValue(res.getWriter(), Map.of("status", code, "message", code == 500 ? "Internal server error" : String.valueOf(e.getMessage())));
        }
    }
}
