package sumdu.edu.ua.persistence.jdbc;

import org.springframework.stereotype.Repository;

import sumdu.edu.ua.core.domain.*;
import sumdu.edu.ua.core.port.*;
import java.sql.*;
import java.util.*;

@Repository
public class JdbcBookRepository implements CatalogRepositoryPort {

    private Book read(ResultSet r) throws SQLException {
        return new Book(r.getLong(1), r.getString(2), r.getString(3), r.getInt(4));
    }

    public Page<Book> search(String q, PageRequest p) {
        String filter = " WHERE LOWER(title) LIKE ? OR LOWER(author) LIKE ?";
        String pattern = "%" + (q == null ? "" : q.toLowerCase(Locale.ROOT)) + "%";
        String sort = switch (p.sort()) {
            case "title" -> "title";
            case "author" -> "author";
            case "pubYear" -> "pub_year";
            default -> "id";
        };
        try (var c = Db.get();
             var s = c.prepareStatement("SELECT id,title,author,pub_year FROM books" + filter + " ORDER BY " + sort + ",id LIMIT ? OFFSET ?");
             var count = c.prepareStatement("SELECT COUNT(*) FROM books" + filter)) {
            s.setString(1, pattern);
            s.setString(2, pattern);
            s.setInt(3, p.size());
            s.setLong(4, p.offset());
            count.setString(1, pattern);
            count.setString(2, pattern);
            var items = new ArrayList<Book>();
            try (var rs = s.executeQuery()) {
                while (rs.next()) {
                    items.add(read(rs));
                }
            }
            try (var rs = count.executeQuery()) {
                rs.next();
                return new Page<>(items, p, rs.getLong(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Book findById(long id) {
        try (var c = Db.get();
             var s = c.prepareStatement("SELECT id,title,author,pub_year FROM books WHERE id=?")) {
            s.setLong(1, id);
            try (var rs = s.executeQuery()) {
                return rs.next() ? read(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Book add(String title, String author, int year) {
        try (var c = Db.get();
             var s = c.prepareStatement("INSERT INTO books(title,author,pub_year) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            s.setString(1, title);
            s.setString(2, author);
            s.setInt(3, year);
            s.executeUpdate();
            try (var rs = s.getGeneratedKeys()) {
                rs.next();
                return new Book(rs.getLong(1), title, author, year);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
