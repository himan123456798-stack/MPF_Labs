package sumdu.edu.ua.core.domain;

public record PageRequest(int page, int size, String sort) {
    public PageRequest {
        if (page < 0 || size < 1 || size > 100 || !java.util.Set.of("id", "title", "author", "pubYear").contains(sort)) {
            throw new IllegalArgumentException("Invalid page, size or sort");
        }
    }

    public long offset() {
        return (long) page * size;
    }
}
