package sumdu.edu.ua.persistence.jdbc;

import java.sql.*;

public final class Db {

    private Db() {
    }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(
                System.getProperty("lab.db.url", "jdbc:h2:file:./data/catalog"),
                "sa", ""
        );
    }
}
