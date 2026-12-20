package sumdu.edu.ua.web.http;

import jakarta.servlet.http.*;
import java.io.*;
import sumdu.edu.ua.core.domain.*;
import sumdu.edu.ua.core.service.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.util.*;
import org.slf4j.*;

public class BooksServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(BooksServlet.class);
    private final ObjectMapper json = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private final CatalogService catalog;
    private final CommentService comments;
    private final int defaultPageSize;

    public BooksServlet(CatalogService catalog, CommentService comments, int defaultPageSize) {
        this.catalog = catalog;
        this.comments = comments;
        this.defaultPageSize = defaultPageSize;
    }

    private String param(HttpServletRequest r, String k, String d) {
        return r.getParameter(k) == null ? d : r.getParameter(k);
    }

    private PageRequest page(HttpServletRequest r) {
        return new PageRequest(Integer.parseInt(param(r, "page", "0")), Integer.parseInt(param(r, "size", String.valueOf(defaultPageSize))), param(r, "sort", "id"));
    }

    private String esc(Object s) {
        return String.valueOf(s)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private boolean api(HttpServletRequest r) {
        return r.getServletPath().equals("/api/books");
    }

    private long id(HttpServletRequest r) {
        String p = r.getPathInfo();
        if (p == null || !p.matches("/[0-9]+")) throw new IllegalArgumentException("Invalid book path");
        return Long.parseLong(p.substring(1));
    }

    protected void doGet(HttpServletRequest r, HttpServletResponse s) throws IOException {
        String path = r.getPathInfo();
        boolean list = path == null || path.equals("/");
        if (api(r)) {
            s.setContentType("application/json;charset=UTF-8");
            Object data = list
                    ? catalog.search(r.getParameter("q"), page(r))
                    : Map.of("book", catalog.get(id(r)), "comments", comments.list(id(r), page(r)));
            json.writeValue(s.getWriter(), data);
            return;
        }
        s.setContentType("text/html;charset=UTF-8");
        StringBuilder h = new StringBuilder("<!doctype html><html lang='uk'><meta charset='UTF-8'><title>Каталог книг</title><body>");
        if (list) {
            var p = catalog.search(r.getParameter("q"), page(r));
            h.append("<h1>Каталог книг</h1><form>Пошук <input name='q' value='"
                    + esc(param(r, "q", ""))
                    + "'> Сторінка <input name='page' value='"
                    + p.request().page()
                    + "'> Розмір <input name='size' value='"
                    + p.request().size()
                    + "'> <select name='sort'>");
            for (String sort : List.of("id", "title", "author", "pubYear"))
                h.append("<option"
                        + (sort.equals(p.request().sort()) ? " selected" : "")
                        + ">"
                        + sort
                        + "</option>");
            h.append("</select><button>Пошук</button></form><p>Знайдено: " + p.total() + "</p><ul>");
            for (Book b : p.items())
                h.append("<li><a href='/books/"
                        + b.id()
                        + "'>"
                        + esc(b.title())
                        + " - "
                        + esc(b.author())
                        + "</a></li>");
            h.append("</ul>");
        } else {
            long b = id(r);
            Book book = catalog.get(b);
            var p = comments.list(b, page(r));
            h.append("<h1>"
                    + esc(book.title())
                    + "</h1><p>"
                    + esc(book.author())
                    + " ("
                    + book.pubYear()
                    + ")</p><h2>Відгуки</h2><ul>");
            for (Comment c : p.items())
                h.append("<li>"
                        + esc(c.author())
                        + ": "
                        + esc(c.text())
                        + " ("
                        + c.createdAt()
                        + ")<form method='post'><input type='hidden' name='commentId' value='"
                        + c.id()
                        + "'><input type='hidden' name='_method' value='delete'><button>Видалити</button></form></li>");
            h.append("</ul><form method='post'>Автор <input name='author' required> Текст <textarea name='text' required></textarea><button>Додати</button></form><a href='/books'>До каталогу</a>");
        }
        s.getWriter().write(h.append("</body></html>").toString());
    }

    protected void doPost(HttpServletRequest r, HttpServletResponse s) throws IOException {
        if (api(r) && (r.getPathInfo() == null || r.getPathInfo().equals("/"))) {
            JsonNode n;
            try {
                n = json.readTree(r.getInputStream());
            } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
                throw new IllegalArgumentException("Invalid JSON", e);
            }
            if (n == null || !n.isObject()) throw new IllegalArgumentException("Invalid JSON");
            var b = catalog.add(n.path("title").asText(null), n.path("author").asText(null), n.path("pubYear").asInt());
            s.setStatus(201);
            s.setContentType("application/json;charset=UTF-8");
            json.writeValue(s.getWriter(), b);
            return;
        }
        long b = id(r);
        if ("delete".equalsIgnoreCase(r.getParameter("_method"))) {
            long c = Long.parseLong(r.getParameter("commentId"));
            comments.delete(b, c);
            log.info("Deleted comment id={} bookId={}", c, b);
        } else {
            var c = comments.add(b, r.getParameter("author"), r.getParameter("text"));
            log.info("Created comment id={} bookId={} author={} length={}", c.id(), b, c.author(), c.text().length());
        }
        s.sendRedirect("/books/" + b);
    }

    protected void doDelete(HttpServletRequest r, HttpServletResponse s) {
        long b = id(r), c = Long.parseLong(r.getParameter("commentId"));
        comments.delete(b, c);
        log.info("Deleted comment id={} bookId={}", c, b);
        s.setStatus(204);
    }
}
