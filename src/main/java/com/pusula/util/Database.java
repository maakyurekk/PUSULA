
package com.pusula.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    private static final String URL =
        "jdbc:mysql://localhost:3306/pusula_db"
        + "?serverTimezone=Europe/Istanbul";

    private static final String USER = "root";

    private static final String PASSWORD = "489000";

    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
            URL, USER, PASSWORD
        );
    }

    public static void main(String[] args) {

        try (Connection connection = getConnection()) {

            System.out.println(
                "PUSULA veri tabani baglantisi basarili."
            );

        } catch (SQLException e) {

            System.out.println(
                "Baglanti hatasi: " + e.getMessage()
            );
        }
    }
}
