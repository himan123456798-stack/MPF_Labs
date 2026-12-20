package sumdu.edu.ua.persistence.jdbc;

import org.springframework.stereotype.Repository;

import sumdu.edu.ua.core.domain.*;
import sumdu.edu.ua.core.port.*;
import java.sql.*;
import java.util.*;
import java.time.OffsetDateTime;

@Repository
public class JdbcCommentRepository implements CommentRepositoryPort {

    private Comment read(ResultSet r) throws SQLException {
        return new Comment(r.getLong(1), r.getLong(2), r.getString(3), r.getString(4), r.getObject(5, OffsetDateTime.class).toInstant());
    }

    public Comment add(long b, String a, String t) {
        try (var c = Db.get();
             var s = c.prepareStatement("INSERT INTO comments(book_id,author,text) VALUES(?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            s.setLong(1, b);
            s.setString(2, a);
            s.setString(3, t);
            s.executeUpdate();
            try (var rs = s.getGeneratedKeys()) {
                rs.next();
                return find(b, rs.getLong(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Comment find(long b, long id) {
        try (var c = Db.get();
             var s = c.prepareStatement("SELECT id,book_id,author,text,created_at FROM comments WHERE book_id=? AND id=?")) {
            s.setLong(1, b);
            s.setLong(2, id);
            try (var rs = s.executeQuery()) {
                return rs.next() ? read(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Page<Comment> list(long b, PageRequest p) {
        try (var c = Db.get();
             var s = c.prepareStatement("SELECT id,book_id,author,text,created_at FROM comments WHERE book_id=? ORDER BY created_at DESC,id DESC LIMIT ? OFFSET ?");
             var count = c.prepareStatement("SELECT COUNT(*) FROM comments WHERE book_id=?")) {
            s.setLong(1, b);
            s.setInt(2, p.size());
            s.setLong(3, p.offset());
            count.setLong(1, b);
            var items = new ArrayList<Comment>();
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

    public void delete(long b, long id) {
        try (var c = Db.get();
             var s = c.prepareStatement("DELETE FROM comments WHERE book_id=? AND id=?")) {
            s.setLong(1, b);
            s.setLong(2, id);
            if (s.executeUpdate() == 0) {
                throw new NoSuchElementException("Comment not found");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
