package com.foodwaste.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu-satunya tempat membuat koneksi JDBC. Konfigurasi dibaca dari config.properties. */
public final class DBConnection {
    private static final Properties P = new Properties();

    static {
        try (InputStream in = new FileInputStream("config.properties")) {
            P.load(in);
        } catch (IOException e) {
            System.err.println("config.properties tidak ditemukan, memakai nilai default.");
        }
    }

    private DBConnection() { }

    public static Connection get() throws SQLException {
        try {
            return DriverManager.getConnection(
                    P.getProperty("db.url", "jdbc:mysql://localhost:3306/foodwaste_db"),
                    P.getProperty("db.user", "root"),
                    P.getProperty("db.password", ""));
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("No suitable driver")) {
                throw new SQLException("Driver JDBC tidak ditemukan. Pastikan mysql-connector-j.jar "
                        + "ada di folder lib dan sudah masuk Referenced Libraries.", e);
            }
            throw e;
        }
    }

    public static int demoDelayMs() {
        try { return Integer.parseInt(P.getProperty("demo.delay.ms", "0").trim()); }
        catch (NumberFormatException e) { return 0; }
    }
}
