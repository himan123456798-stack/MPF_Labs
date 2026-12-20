package web;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import db.CommentDao;

import java.sql.SQLException;

public class AppInit implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent e) {

        try {
            new CommentDao().init();

        } catch (SQLException ex) {
            throw new RuntimeException(
                    "Database initialization failed", ex);
        }
    }
}