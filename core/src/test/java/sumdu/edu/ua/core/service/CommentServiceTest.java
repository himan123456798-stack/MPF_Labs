package sumdu.edu.ua.core.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.exceptions.BookNotFoundException;
import sumdu.edu.ua.core.exceptions.CommentTooOldException;
import sumdu.edu.ua.core.exceptions.InvalidCommentDeleteException;
import sumdu.edu.ua.core.exceptions.InvalidCommentTextException;
import sumdu.edu.ua.core.port.CommentRepositoryPort;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommentServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");
    private static final Instant RECENT = NOW.minus(1, ChronoUnit.HOURS);
    private final CommentRepositoryPort repo = mock(CommentRepositoryPort.class);
    private final CatalogService catalog = mock(CatalogService.class);
    private CommentService service;

    @BeforeEach
    void setUp() {
        service = new CommentService(repo, catalog, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void invalidBookId() {
        assertThrows(InvalidCommentDeleteException.class, () -> service.delete(0, 2, RECENT));
        verifyNoInteractions(repo, catalog);
    }

    @Test
    void invalidCommentId() {
        assertThrows(InvalidCommentDeleteException.class, () -> service.delete(1, -2, RECENT));
        verifyNoInteractions(repo, catalog);
    }

    @Test
    void missingCreatedAt() {
        assertThrows(InvalidCommentDeleteException.class, () -> service.delete(1, 2, null));
        verifyNoInteractions(repo, catalog);
    }

    @Test
    void oldComment() {
        assertThrows(CommentTooOldException.class,
                () -> service.delete(1, 2, NOW.minus(25, ChronoUnit.HOURS)));
        verifyNoInteractions(repo, catalog);
    }

    @Test
    void futureDate() {
        assertThrows(InvalidCommentDeleteException.class,
                () -> service.delete(1, 2, NOW.plusSeconds(60)));
        verifyNoInteractions(repo, catalog);
    }

    @Test
    void validDeleteCallsRepository() {
        storedAt(RECENT);
        service.delete(1, 2, RECENT);
        verify(repo).delete(1, 2);
    }

    @Test
    void exactly24HoursIsAllowed() {
        Instant boundary = NOW.minus(24, ChronoUnit.HOURS);
        storedAt(boundary);
        service.delete(1, 2, boundary);
        verify(repo).delete(1, 2);
    }

    @Test
    void forgedRecentDateCannotDeleteOldComment() {
        storedAt(NOW.minus(48, ChronoUnit.HOURS));
        assertThrows(CommentTooOldException.class, () -> service.delete(1, 2, RECENT));
        verify(repo, never()).delete(anyLong(), anyLong());
    }

    @Test
    void legacyDeleteUsesDatabaseDate() {
        storedAt(RECENT);
        service.delete(1, 2);
        verify(repo).delete(1, 2);
    }

    @Test
    void legacyDeleteRejectsOldComment() {
        storedAt(NOW.minus(25, ChronoUnit.HOURS));
        assertThrows(CommentTooOldException.class, () -> service.delete(1, 2));
        verify(repo, never()).delete(anyLong(), anyLong());
    }

    @Test
    void missingBookThrowsOwnException() {
        when(catalog.get(1)).thenThrow(new NoSuchElementException("Book not found"));
        assertThrows(BookNotFoundException.class, () -> service.delete(1, 2, RECENT));
        verifyNoInteractions(repo);
    }

    @Test
    void missingCommentCannotBeDeleted() {
        assertThrows(NoSuchElementException.class, () -> service.delete(1, 2, RECENT));
        verify(repo, never()).delete(anyLong(), anyLong());
    }

    @Test
    void blankTextRejected() {
        assertThrows(InvalidCommentTextException.class, () -> service.add(1, "Admin", "  "));
        verifyNoInteractions(repo, catalog);
    }

    @Test
    void longTextRejected() {
        assertThrows(InvalidCommentTextException.class, () -> service.validateText("a".repeat(1001)));
        verifyNoInteractions(repo, catalog);
    }

    @Test
    void validTextTrimmed() {
        assertEquals("Hello", service.validateText(" Hello "));
        verifyNoInteractions(repo, catalog);
    }

    private void storedAt(Instant date) {
        when(repo.find(1, 2)).thenReturn(new Comment(2, 1, "Admin", "Text", date));
    }
}
