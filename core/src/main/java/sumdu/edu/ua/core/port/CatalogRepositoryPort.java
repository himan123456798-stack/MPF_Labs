package sumdu.edu.ua.core.port;

import sumdu.edu.ua.core.domain.*;

public interface CatalogRepositoryPort {
    Page<Book> search(String q, PageRequest p);

    Book findById(long id);

    Book add(String title, String author, int pubYear);
}
