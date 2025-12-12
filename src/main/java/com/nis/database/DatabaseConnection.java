package com.nis.database;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
   private static final Dotenv dotenv = Dotenv.load();

    private final static String URL = dotenv.get("DATABASE_URL");
    private final static String USER = dotenv.get("DATABASE_USER");
    private final static String PASS = dotenv.get("DATABASE_PASS");


    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL,USER,PASS);
    }

}
