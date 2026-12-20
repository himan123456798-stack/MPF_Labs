package sumdu.edu.ua.core.port;

import sumdu.edu.ua.core.domain.*;

public interface CommentRepositoryPort {
    Comment add(long bookId, String author, String text);

    Page<Comment> list(long bookId, PageRequest p);

    Comment find(long bookId, long id);

    void delete(long bookId, long id);
}
