package sumdu.edu.ua.persistence.jdbc;

import java.nio.charset.StandardCharsets;

public class DbInit {

    public static void init() {
        try (var c = Db.get(); var st = c.createStatement(); var in = DbInit.class.getResourceAsStream("/schema.sql")) {
            for (String sql : new String(in.readAllBytes(), StandardCharsets.UTF_8).split(";")) {
                if (!sql.isBlank()) {
                    st.execute(sql);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Schema initialization failed", e);
        }
    }
}
