package vn.nhom.thuexe.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class KetNoiDatabase {
    private KetNoiDatabase() {}

    public static Connection mo() throws IOException, SQLException {
        return mo(System.getProperty("db.config", "config/database.properties"));
    }

    public static Connection moUngDung() throws IOException, SQLException {
        return mo(System.getProperty("app.db.config", "config/database.app.properties"));
    }

    private static Connection mo(String file) throws IOException, SQLException {
        Properties config = new Properties();
        Path path = Path.of(file);
        try (var input = Files.newBufferedReader(path)) {
            config.load(input);
        }
        String url = config.getProperty("db.url", "").trim();
        if (!url.startsWith("jdbc:sqlserver://")) {
            throw new IOException("Thiếu db.url SQL Server trong cấu hình kết nối");
        }
        Properties login = new Properties();
        login.setProperty("loginTimeout", "10");
        for (String key : new String[] {"user", "password"}) {
            String value = config.getProperty("db." + key, "");
            if (!value.isBlank() && !value.startsWith("YOUR_")) {
                login.setProperty(key, value);
            }
        }
        boolean windows = url.matches("(?is).*;\\s*integratedSecurity\\s*=\\s*true\\s*(;.*)?");
        if (!windows && (!login.containsKey("user") || !login.containsKey("password"))) {
            throw new IOException("Cần điền db.user và db.password trong " + file);
        }
        return DriverManager.getConnection(url, login);
    }
}
