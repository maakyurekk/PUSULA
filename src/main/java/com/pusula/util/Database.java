package com.pusula.util;

import java.sql.*;
import java.nio.file.*;
import java.io.IOException;

public final class Database {
    private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/pusula_v2_db?serverTimezone=Europe/Istanbul";
    private static boolean demoHazir;

    public static boolean demo() {
        return "demo".equalsIgnoreCase(System.getProperty("pusula.mode", System.getenv().getOrDefault("PUSULA_MODE", "mysql")));
    }

    private static String demoUrl() throws SQLException {
        String appData = System.getenv("LOCALAPPDATA");
        Path root = Path.of(System.getProperty("pusula.dataDir",
                appData == null || appData.isBlank()
                    ? Path.of(System.getProperty("user.home"), ".pusula", "sunum").toString()
                    : Path.of(appData, "PUSULA", "Sunum").toString()));
        try { Files.createDirectories(root); }
        catch (IOException e) { throw new SQLException("Sunum veritabanı klasörü oluşturulamadı.", e); }
        return "jdbc:h2:file:" + root.resolve("pusula").toAbsolutePath().toString().replace('\\', '/')
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE";
    }

    public static synchronized Connection getConnection() throws SQLException {
        if (demo()) {
            String url = demoUrl();
            if (!demoHazir) {
                try (Connection c = DriverManager.getConnection(url, "sa", "")) {
                    DemoDatabase.initialize(c);
                    demoHazir = true;
                }
            }
            return DriverManager.getConnection(url, "sa", "");
        }
        String password = System.getenv("PUSULA_DB_PASSWORD");
        if (password == null) throw new SQLException("PUSULA_DB_PASSWORD tanımlanmamış.");
        return DriverManager.getConnection(System.getenv().getOrDefault("PUSULA_V2_DB_URL", MYSQL_URL),
                System.getenv().getOrDefault("PUSULA_DB_USER", "root"), password);
    }

    public static void main(String[] args) {
        try (Connection c = getConnection()) {
            System.out.println("Veritabanı bağlantısı başarılı.");
        } catch (SQLException e) {
            System.err.println("Bağlantı hatası: " + e.getMessage());
            System.exit(1);
        }
    }
}
