package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Satu-satunya tempat yang tahu cara "menyambung" ke database.
 * Kalau password / nama database beda, cukup ubah di sini.
 */
public class DBConnection {

    // Default XAMPP: user root, password kosong
    private static final String URL  = "jdbc:mysql://localhost:3306/salon_db";
    private static final String USER = "root";
    private static final String PASS = "";

    private DBConnection() { }

    /** Setiap pemanggil dapat koneksi baru dan wajib menutupnya (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
