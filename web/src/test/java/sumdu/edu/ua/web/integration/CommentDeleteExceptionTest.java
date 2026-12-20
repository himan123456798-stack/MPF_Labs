package sumdu.edu.ua.web.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import sumdu.edu.ua.core.exceptions.BookNotFoundException;
import sumdu.edu.ua.core.exceptions.CommentTooOldException;
import sumdu.edu.ua.core.exceptions.InvalidCommentDeleteException;
import sumdu.edu.ua.core.exceptions.InvalidCommentTextException;
import sumdu.edu.ua.core.service.CommentService;
import sumdu.edu.ua.web.AppInit;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = AppInit.class, properties = {
        "lab.db.url=jdbc:h2:mem:lab10_mockmvc",
        "app.mail.enabled=false",
        "app.auth.admin-email=admin@example.com",
        "app.auth.admin-password=Lab10-test-password"
})
@AutoConfigureMockMvc(addFilters = false)
class CommentDeleteExceptionTest {

    private static final String OLD = "Коментар створено більше ніж 24 години тому і не може бути видалений";
    private static final String DATE = "2024-01-01T00:00:00Z";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CommentService commentService;

    @Test
    void tooOldCommentReturns400() throws Exception {
        doThrow(new CommentTooOldException(OLD)).when(commentService)
                .delete(eq(1L), eq(2L), any(Instant.class));
        mockMvc.perform(post("/comments/delete")
                        .param("bookId", "1").param("commentId", "2").param("createdAt", DATE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(OLD));
    }

    @Test
    void invalidIdReturns400() throws Exception {
        String message = "Некоректний ідентифікатор книги або коментаря";
        doThrow(new InvalidCommentDeleteException(message)).when(commentService)
                .delete(eq(0L), eq(2L), any(Instant.class));
        mockMvc.perform(post("/comments/delete")
                        .param("bookId", "0").param("commentId", "2").param("createdAt", DATE))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(message));
    }

    @Test
    void missingDateReturns400() throws Exception {
        String message = "Відсутня дата створення коментаря";
        doThrow(new InvalidCommentDeleteException(message)).when(commentService).delete(1L, 2L, null);
        mockMvc.perform(post("/comments/delete").param("bookId", "1").param("commentId", "2"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(message));
    }

    @Test
    void missingBookReturns404() throws Exception {
        doThrow(new BookNotFoundException("Книгу не знайдено")).when(commentService)
                .delete(eq(999L), eq(2L), any(Instant.class));
        mockMvc.perform(post("/comments/delete")
                        .param("bookId", "999").param("commentId", "2").param("createdAt", DATE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Книгу не знайдено"));
    }

    @Test
    void successfulDeleteRedirects() throws Exception {
        mockMvc.perform(post("/comments/delete")
                        .param("bookId", "1").param("commentId", "2").param("createdAt", DATE))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/comments?bookId=1"));
        verify(commentService).delete(1L, 2L, Instant.parse(DATE));
    }

    @Test
    void invalidTextRedirectsToMvcErrorPage() throws Exception {
        String message = "Текст коментаря має містити від 1 до 1000 символів";
        when(commentService.add(1L, "admin@example.com", " "))
                .thenThrow(new InvalidCommentTextException(message));
        mockMvc.perform(post("/comments").principal(() -> "admin@example.com")
                        .param("bookId", "1").param("text", " "))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/comments/error"))
                .andExpect(flash().attribute("errorMessage", message));
    }
}
