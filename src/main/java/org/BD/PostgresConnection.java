package org.BD;

import io.github.cdimascio.dotenv.Dotenv;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class PostgresConnection {

    private static PostgresConnection instance;

    private final String url;
    private final String user;
    private final String password;
    private Connection connection;

    private PostgresConnection() {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        this.url = dotenv.get("URLPG");
        this.user = dotenv.get("USERPG");
        this.password = dotenv.get("PASSWORDPG");
    }

    public static synchronized PostgresConnection getInstance() {
        if (instance == null) {
            instance = new PostgresConnection();
        }
        return instance;
    }

    // Retorna sempre la mateixa connexió (la reobre si s'ha tancat). No es tanca als DAO.
    public synchronized Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(url, user, password);
            }
        } catch (SQLException e) {
            System.err.println("Connexió PostgreSQL fallida: " + e.getMessage());
            return null;
        }
        return connection;
    }
}