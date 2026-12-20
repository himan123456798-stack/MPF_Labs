package sumdu.edu.ua.core.domain;

public record User(long id, String email, String password, String nickname,
                   String role, boolean verified, String verificationToken) {

    @Override
    public String toString() {
        return "User[id=" + id + ", nickname=" + nickname + ", role=" + role + "]";
    }
}
