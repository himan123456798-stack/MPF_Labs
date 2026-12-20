package sumdu.edu.ua.persistence.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 32)
    private String role;

    // No remove cascade: comments survive user deletion (ON DELETE SET NULL).
    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<CommentEntity> comments = new ArrayList<>();

    protected UserEntity() {
    }

    public UserEntity(String username) {
        this.username = username;
        this.password = "{disabled}";
        this.role = "USER";
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    void addComment(CommentEntity comment) {
        comments.add(comment);
    }

    void removeComment(CommentEntity comment) {
        comments.remove(comment);
    }
}
