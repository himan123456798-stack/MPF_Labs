package sumdu.edu.ua.persistence.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import sumdu.edu.ua.persistence.entity.CommentEntity;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<CommentEntity, Long> {

    Page<CommentEntity> findByBookId(long bookId, Pageable pageable);

    Optional<CommentEntity> findByBookIdAndId(long bookId, long id);

    List<CommentEntity> findByUserIdOrderByCreatedAtDescIdDesc(long userId);

    List<CommentEntity> findByUserId(Long userId);
}
