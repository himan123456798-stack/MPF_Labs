package sumdu.edu.ua.core.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import sumdu.edu.ua.core.domain.*;
import sumdu.edu.ua.core.port.*;
import java.time.*;

class CommentServiceTest {
    @Test
    void deletionWindow() {
        Instant now = Instant.parse("2026-01-01T12:00:00Z");
        var catalog = new CatalogService(new CatalogRepositoryPort() {
            public Book findById(long id) {
                return new Book(id, "A", "B", 2020);
            }
            public Book add(String t, String a, int y) {
                throw new UnsupportedOperationException();
            }
            public Book update(long id, String t, String a, int y) {
                throw new UnsupportedOperationException();
            }
            public void delete(long id) {
                throw new UnsupportedOperationException();
            }
            public Page<Book> search(String q, PageRequest p) {
                throw new UnsupportedOperationException();
            }
        });
        class Repo implements CommentRepositoryPort {
            Instant created = now.minusSeconds(86399);
            boolean deleted;
            public Comment find(long b, long id) {
                return new Comment(id, b, "A", "B", created);
            }
            public void delete(long b, long id) {
                deleted = true;
            }
            public Comment add(long b, String a, String t) {
                throw new UnsupportedOperationException();
            }
            public java.util.List<Comment> findByUserId(long id) {
                throw new UnsupportedOperationException();
            }
            public Page<Comment> list(long b, PageRequest p) {
                throw new UnsupportedOperationException();
            }
        }
        var repo = new Repo();
        var service = new CommentService(repo, catalog, Clock.fixed(now, ZoneOffset.UTC));
        service.delete(1, 1);
        assertTrue(repo.deleted);
        repo.deleted = false;
        repo.created = now.minusSeconds(86400);
        assertThrows(IllegalStateException.class, () -> service.delete(1, 1));
        assertFalse(repo.deleted);
    }
}
