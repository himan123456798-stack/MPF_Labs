package sumdu.edu.ua.core.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.Page;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.port.CatalogRepositoryPort;

import java.util.NoSuchElementException;

@Service
@Transactional(readOnly = true)
public class CatalogService {

    private final CatalogRepositoryPort repo;

    public CatalogService(CatalogRepositoryPort repo) {
        this.repo = repo;
    }

    public Page<Book> search(String q, PageRequest p) {
        return repo.search(q, p);
    }

    public Book get(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid id");
        }
        Book b = repo.findById(id);
        if (b == null) {
            throw new NoSuchElementException("Book not found");
        }
        return b;
    }

    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public Book add(String title, String author, int year) {
        return repo.add(validate(title, 255), validate(author, 255), validateYear(year));
    }

    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public Book update(long id, String title, String author, int year) {
        get(id);
        return repo.update(id, validate(title, 255), validate(author, 255), validateYear(year));
    }

    @Transactional
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public void delete(long id) {
        get(id);
        repo.delete(id);
    }

    static String validate(String s, int max) {
        if (s == null || s.isBlank() || s.trim().length() > max) {
            throw new IllegalArgumentException("Invalid text field");
        }
        return s.trim();
    }

    private int validateYear(int y) {
        if (y <= 0) {
            throw new IllegalArgumentException("Invalid year");
        }
        return y;
    }
}
