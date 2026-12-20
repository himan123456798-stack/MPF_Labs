package sumdu.edu.ua.core.domain;

import java.time.Instant;

public record Comment(long id, long bookId, String author, String text, Instant createdAt, Long userId) {

    public Comment(long id, long bookId, String author, String text, Instant createdAt) {
        this(id, bookId, author, text, createdAt, null);
    }
}
