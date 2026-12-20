package sumdu.edu.ua.core.service;

import org.springframework.stereotype.Service;

import sumdu.edu.ua.core.domain.*;
import sumdu.edu.ua.core.port.*;

import java.util.NoSuchElementException;

@Service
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

    public Book add(String title, String author, int year) {
        return repo.add(validate(title, 255), validate(author, 255), validateYear(year));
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
