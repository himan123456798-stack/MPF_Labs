package sumdu.edu.ua.web.error;

import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sumdu.edu.ua.core.exceptions.InvalidCommentTextException;
import sumdu.edu.ua.web.http.CommentsController;

@ControllerAdvice(assignableTypes = CommentsController.class)
@Order(0)
public class MvcExceptionHandler {

    @ExceptionHandler(InvalidCommentTextException.class)
    public String handleInvalidText(InvalidCommentTextException ex, RedirectAttributes redirect) {
        redirect.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/comments/error";
    }
}
