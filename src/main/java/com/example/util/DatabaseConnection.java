package com.example.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // Если сервер называется "kursach" и он на стандартном порту 5432
    private static final String URL = "jdbc:postgresql://localhost:5432/container_crm_db";

    // НО! Если сервер именно называется "kursach" и это отдельный экземпляр PostgreSQL
    // то возможно нужно указать другое подключение:
    // private static final String URL = "jdbc:postgresql://localhost:5433/container_crm_db"; // если порт другой
    // или
    // private static final String URL = "jdbc:postgresql://kursach:5432/container_crm_db"; // если это имя хоста

    private static final String USER = "postgres";
    private static final String PASSWORD = "12345"; // попробуй также "postgres" или то что помнишь

    private static Connection connection = null;

    static {
        try {
            Class.forName("org.postgresql.Driver");
            System.out.println("✅ PostgreSQL JDBC Driver загружен");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ PostgreSQL JDBC Driver не найден!");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Подключение к PostgreSQL успешно!");
                System.out.println("   База данных: " + connection.getCatalog());
            } catch (SQLException e) {
                System.err.println("❌ Ошибка подключения к базе данных!");
                System.err.println("   URL: " + URL);
                System.err.println("   USER: " + USER);
                throw e;
            }
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("🔌 Соединение с БД закрыто");
            } catch (SQLException e) {
                System.err.println("Ошибка при закрытии соединения: " + e.getMessage());
            }
        }
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println("✅ Тест подключения успешен!");
            System.out.println("   Каталог: " + conn.getCatalog());
            System.out.println("   Схема: " + conn.getSchema());
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Тест подключения провален: " + e.getMessage());
            return false;
        }
    }
}