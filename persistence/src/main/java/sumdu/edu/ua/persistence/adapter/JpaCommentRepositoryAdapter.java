package sumdu.edu.ua.persistence.adapter;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import sumdu.edu.ua.core.domain.Comment;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CommentRepositoryPort;
import sumdu.edu.ua.persistence.entity.CommentEntity;
import sumdu.edu.ua.persistence.entity.UserEntity;
import sumdu.edu.ua.persistence.repository.BookRepository;
import sumdu.edu.ua.persistence.repository.CommentRepository;
import sumdu.edu.ua.persistence.repository.UserRepository;

import java.time.Clock;
import java.util.List;
import java.util.NoSuchElementException;

@Repository
public class JpaCommentRepositoryAdapter implements CommentRepositoryPort {

    private final CommentRepository comments;
    private final BookRepository books;
    private final UserRepository users;
    private final Clock clock;

    public JpaCommentRepositoryAdapter(CommentRepository comments, BookRepository books,
                                       UserRepository users, Clock clock) {
        this.comments = comments;
        this.books = books;
        this.users = users;
        this.clock = clock;
    }

    @Override
    public Comment add(long bookId, String author, String text) {
        var book = books.findById(bookId)
                .orElseThrow(() -> new NoSuchElementException("Book not found"));
        var user = users.findByEmail(author)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        return toDomain(comments.save(new CommentEntity(book, user, text, clock.instant())));
    }

    @Override
    public Page<Comment> list(long bookId, PageRequest request) {
        var pageable = org.springframework.data.domain.PageRequest.of(
                request.page(), request.size(), Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        var result = comments.findByBookId(bookId, pageable);
        return new Page<>(result.map(JpaCommentRepositoryAdapter::toDomain).getContent(),
                request, result.getTotalElements());
    }

    @Override
    public Comment find(long bookId, long id) {
        return comments.findByBookIdAndId(bookId, id)
                .map(JpaCommentRepositoryAdapter::toDomain).orElse(null);
    }

    @Override
    public List<Comment> findByUserId(long userId) {
        return comments.findByUserIdOrderByCreatedAtDescIdDesc(userId).stream()
                .map(JpaCommentRepositoryAdapter::toDomain).toList();
    }

    @Override
    public void delete(long bookId, long id) {
        var comment = comments.findByBookIdAndId(bookId, id)
                .orElseThrow(() -> new NoSuchElementException("Comment not found"));
        comment.detachFromCollections();
        comments.delete(comment);
    }

    private static Comment toDomain(CommentEntity comment) {
        Long userId = comment.getUser() == null ? null : comment.getUser().getId();
        return new Comment(comment.getId(), comment.getBook().getId(), comment.getAuthor(),
                comment.getText(), comment.getCreatedAt(), userId);
    }
}
