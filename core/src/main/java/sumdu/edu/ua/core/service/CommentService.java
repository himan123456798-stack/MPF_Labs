package sumdu.edu.ua.core.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;

import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.core.exceptions.BookNotFoundException;
import sumdu.edu.ua.core.exceptions.CommentTooOldException;
import sumdu.edu.ua.core.exceptions.InvalidCommentDeleteException;
import sumdu.edu.ua.core.exceptions.InvalidCommentTextException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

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
    @PreAuthorize("hasRole('ADMIN')")
    public Comment add(long bookId, String author, String text) {
        String validText = validateText(text);
        catalog.get(bookId);

        return repo.add(
                bookId,
                CatalogService.validate(author, 128),
                validText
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

    public String validateText(String text) {
        if (text == null || text.isBlank() || text.trim().length() > 1000) {
            throw new InvalidCommentTextException(
                    "Текст коментаря має містити від 1 до 1000 символів"
            );
        }
        return text.trim();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(long bookId, long commentId, Instant createdAt) {
        validateIds(bookId, commentId);
        validateCreatedAt(createdAt);

        // The form timestamp is not trusted as the authoritative creation time.
        Comment stored = findForDeletion(bookId, commentId);
        validateCreatedAt(stored.createdAt());
        repo.delete(bookId, commentId);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(long bookId, long commentId) {
        // Preserve the REST routes from previous labs, which have no timestamp.
        validateIds(bookId, commentId);
        Comment stored = findForDeletion(bookId, commentId);
        validateCreatedAt(stored.createdAt());
        repo.delete(bookId, commentId);
    }

    private void validateIds(long bookId, long commentId) {
        if (bookId <= 0 || commentId <= 0) {
            throw new InvalidCommentDeleteException(
                    "Некоректний ідентифікатор книги або коментаря"
            );
        }
    }

    private void validateCreatedAt(Instant createdAt) {
        if (createdAt == null) {
            throw new InvalidCommentDeleteException("Відсутня дата створення коментаря");
        }
        if (createdAt.isAfter(clock.instant())) {
            throw new InvalidCommentDeleteException("Дата створення коментаря знаходиться в майбутньому");
        }
        if (createdAt.isBefore(clock.instant().minus(Duration.ofHours(24)))) {
            throw new CommentTooOldException(
                    "Коментар створено більше ніж 24 години тому і не може бути видалений"
            );
        }
    }

    private Comment findForDeletion(long bookId, long commentId) {
        try {
            catalog.get(bookId);
        } catch (NoSuchElementException ex) {
            throw new BookNotFoundException("Книгу не знайдено");
        }
        Comment comment = repo.find(bookId, commentId);
        if (comment == null) {
            throw new NoSuchElementException("Comment not found");
        }
        return comment;
    }
}
