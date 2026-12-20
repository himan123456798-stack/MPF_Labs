package sumdu.edu.ua.core.port;

import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;

import java.util.List;

public interface CommentRepositoryPort {
    Comment add(long bookId, String author, String text);

    Page<Comment> list(long bookId, PageRequest p);

    Comment find(long bookId, long id);

    void delete(long bookId, long id);

    List<Comment> findByUserId(long userId);
}
