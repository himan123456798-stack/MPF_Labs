package sumdu.edu.ua.core.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional(readOnly = true)
public class CommentService {

    private final CommentRepositoryPort repo;
    private final CatalogService catalog;
    private final Clock clock;

    public CommentService(CommentRepositoryPort repo,
                          CatalogService catalog,
                          Clock clock) {
        this.repo = repo;
        this.catalog = catalog;
        this.clock = clock;
    }

    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public Comment add(long bookId, String author, String text) {
        catalog.get(bookId);

        return repo.add(
                bookId,
                CatalogService.validate(author, 128),
                CatalogService.validate(text, 1000)
        );
    }

    public Page<Comment> list(long bookId, PageRequest p) {
        catalog.get(bookId);

        return repo.list(bookId, p);
    }

    public List<Comment> getCommentsByUser(long userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user id");
        }
        return repo.findByUserId(userId);
    }

    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public void delete(long bookId, long id) {
        catalog.get(bookId);

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid comment id");
        }

        Comment c = repo.find(bookId, id);

        if (c == null) {
            throw new NoSuchElementException("Comment not found");
        }

        if (!clock.instant().isBefore(
                c.createdAt().plus(Duration.ofHours(24)))) {
            throw new IllegalStateException("Comment too old to delete");
        }

        repo.delete(bookId, id);
    }
}
