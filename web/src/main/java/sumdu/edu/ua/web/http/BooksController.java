package sumdu.edu.ua.web.http;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import sumdu.edu.ua.core.domain.Book;
import sumdu.edu.ua.core.domain.PageRequest;
import sumdu.edu.ua.core.service.CatalogService;
import sumdu.edu.ua.web.mail.MailService;

@Controller
@RequestMapping("/books")
public class BooksController {

    private final CatalogService catalog;
    private final MailService mailService;
    private final int defaultPageSize;

    public BooksController(CatalogService catalog,
                           MailService mailService,
                           @Value("${catalog.default-page-size}") int defaultPageSize) {
        this.catalog = catalog;
        this.mailService = mailService;
        this.defaultPageSize = defaultPageSize;
    }

    @GetMapping
    public String getAllBooks(@RequestParam(required = false) String q,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(required = false) Integer size,
                              @RequestParam(defaultValue = "id") String sort,
                              Model model) {
        var result = catalog.search(q, new PageRequest(page,
                size == null ? defaultPageSize : size, sort));
        model.addAttribute("books", result.items());
        model.addAttribute("page", result.request().page());
        model.addAttribute("size", result.request().size());
        model.addAttribute("sort", sort);
        model.addAttribute("total", result.total());
        model.addAttribute("hasNext", (page + 1L) * result.request().size() < result.total());
        model.addAttribute("q", q == null ? "" : q);
        return "books";
    }

    @GetMapping({"/add", "/new"})
    public String showAddForm(Model model) {
        model.addAttribute("bookForm", new BookForm());
        return "book-form";
    }

    @PostMapping({"", "/add"})
    public String addBook(@ModelAttribute("bookForm") BookForm book,
                          BindingResult binding) {
        if (binding.hasErrors()) {
            return "book-form";
        }
        if (book.getPubYear() == null) {
            binding.reject("error.book");
            return "book-form";
        }
        Book savedBook;
        try {
            savedBook = catalog.add(book.getTitle(), book.getAuthor(), book.getPubYear());
        } catch (IllegalArgumentException ex) {
            binding.reject("error.book");
            return "book-form";
        }
        mailService.sendNewBookEmail(savedBook);
        return "redirect:/books";
    }

    @GetMapping("/{id}")
    public String getBook(@PathVariable long id) {
        catalog.get(id);
        return "redirect:/comments?bookId=" + id;
    }
}
