package sumdu.edu.ua.persistence.adapter;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;
import sumdu.edu.ua.persistence.entity.BookEntity;
import sumdu.edu.ua.persistence.repository.BookRepository;

@Repository
public class JpaCatalogRepositoryAdapter implements CatalogRepositoryPort {

    private final BookRepository repository;

    public JpaCatalogRepositoryAdapter(BookRepository repository) {
        this.repository = repository;
    }

    @Override
    public Page<Book> search(String q, PageRequest request) {
        Sort sort = Sort.by(request.sort());
        if (!"id".equals(request.sort())) {
            sort = sort.and(Sort.by("id"));
        }
        var pageable = org.springframework.data.domain.PageRequest.of(
                request.page(), request.size(), sort);
        var result = q == null || q.isEmpty()
                ? repository.findAll(pageable)
                : repository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(q, q, pageable);
        return new Page<>(result.map(JpaCatalogRepositoryAdapter::toDomain).getContent(),
                request, result.getTotalElements());
    }

    @Override
    public Book findById(long id) {
        return repository.findById(id).map(JpaCatalogRepositoryAdapter::toDomain).orElse(null);
    }

    @Override
    public Book add(String title, String author, int pubYear) {
        return toDomain(repository.save(new BookEntity(title, author, pubYear)));
    }

    @Override
    public Book update(long id, String title, String author, int pubYear) {
        BookEntity book = repository.findById(id).orElseThrow();
        book.update(title, author, pubYear);
        return toDomain(repository.save(book));
    }

    @Override
    public void delete(long id) {
        repository.deleteById(id);
    }

    private static Book toDomain(BookEntity book) {
        return new Book(book.getId(), book.getTitle(), book.getAuthor(), book.getPubYear());
    }
}
