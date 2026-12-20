package web;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import db.CommentDao;

import java.io.IOException;
import java.sql.SQLException;

public class CommentsServlet extends HttpServlet {

    private final CommentDao dao = new CommentDao();

    private final ObjectMapper om = new ObjectMapper();

    private static final Logger log =
            LoggerFactory.getLogger(CommentsServlet.class);

    @Override
    protected void doGet(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws IOException {

        try {
            var comments = dao.list();

            resp.setContentType(
                    "application/json;charset=UTF-8");

            resp.setStatus(HttpServletResponse.SC_OK);

            om.writeValue(resp.getWriter(), comments);

        } catch (SQLException e) {

            log.error("Database read error", e);

            resp.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "DB error"
            );
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest req,
            HttpServletResponse resp
    ) throws IOException {

        req.setCharacterEncoding("UTF-8");

        String author = req.getParameter("author");
        String text = req.getParameter("text");

        if (author == null
                || author.isBlank()
                || author.length() > 64) {

            resp.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Author must contain 1-64 characters"
            );

            return;
        }

        if (text == null
                || text.isBlank()
                || text.length() > 1000) {

            resp.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Text must contain 1-1000 characters"
            );

            return;
        }

        try {

            author = author.trim();
            text = text.trim();

            long id = dao.add(author, text);

            log.info(
                    "New comment: id={}, author={}, length={}",
                    id,
                    author,
                    text.length()
            );

            resp.setStatus(
                    HttpServletResponse.SC_NO_CONTENT);

        } catch (SQLException e) {

            log.error("Database insert error", e);

            resp.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "DB error"
            );
        }
    }
}