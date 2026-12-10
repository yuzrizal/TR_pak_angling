package siasat.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class untuk mengelola koneksi database MySQL/MariaDB.
 */
public class DbConnection {

    private static final String URL = System.getProperty(
            "siasat.db.url",
            "jdbc:mysql://localhost:3306/siasat?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true"
    );
    private static final String USER = System.getProperty("siasat.db.user", "root");
    private static final String PASSWORD = System.getProperty("siasat.db.password", "");

    private DbConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
