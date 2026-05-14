package db;

import java.sql.*;

/**
 * Менеджер підключення до SQLite бази даних.
 * Завдання 1: створення таблиці з початковими даними.
 * Завдання 2: підключення / від'єднання від БД.
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:notebooks.db";
    private Connection connection;

    // ── Завдання 2: Підключення до БД ──────────────────────────────
    public void connect() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
            connection.setAutoCommit(true);
            System.out.println("✅ Підключено до бази даних: notebooks.db");
            initSchema();
        } else {
            System.out.println("ℹ️  Вже підключено до бази даних.");
        }
    }

    // ── Завдання 2: Від'єднання від БД ─────────────────────────────
    public void disconnect() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
            System.out.println("🔌 Від'єднано від бази даних.");
        }
    }

    public Connection getConnection() { return connection; }

    public boolean isConnected() {
        try { return connection != null && !connection.isClosed(); }
        catch (SQLException e) { return false; }
    }

    // ── Завдання 1: Створення таблиці та наповнення даними ─────────
    private void initSchema() throws SQLException {
        try (Statement stmt = connection.createStatement()) {

            // DDL — створення таблиці
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS notebooks (
                    id          INTEGER PRIMARY KEY AUTOINCREMENT,
                    brand       TEXT    NOT NULL,
                    name        TEXT    NOT NULL,
                    pages       INTEGER NOT NULL CHECK(pages > 0),
                    cover_type  TEXT    NOT NULL CHECK(cover_type IN ('тверда','м''яка')),
                    country     TEXT    NOT NULL,
                    page_style  TEXT    NOT NULL CHECK(page_style IN ('клітинка','лінійка','порожньо'))
                )
            """);

            // Заповнення тестовими даними (тільки якщо таблиця порожня)
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM notebooks");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.executeUpdate("""
                    INSERT INTO notebooks (brand, name, pages, cover_type, country, page_style) VALUES
                    ('Moleskine',  'Classic Ruled',      240, 'тверда',  'Італія',  'лінійка'),
                    ('Moleskine',  'Squared Notebook',   192, 'тверда',  'Італія',  'клітинка'),
                    ('Moleskine',  'Plain Soft',         192, 'м''яка',  'Італія',  'порожньо'),
                    ('Leuchtturm', 'Master Slim A4',     235, 'тверда',  'Німеччина','лінійка'),
                    ('Leuchtturm', 'Bullet Journal',     240, 'тверда',  'Німеччина','клітинка'),
                    ('Leuchtturm', 'Pocket Softcover',   123, 'м''яка',  'Німеччина','лінійка'),
                    ('Rhodia',     'Webnotebook',        192, 'тверда',  'Франція', 'клітинка'),
                    ('Rhodia',     'Softcover Bloc',      80, 'м''яка',  'Франція', 'лінійка'),
                    ('Oxford',     'Office My Notes',    180, 'тверда',  'Франція', 'лінійка'),
                    ('Kite',       'Шкільний А5',        96,  'м''яка',  'Україна', 'клітинка'),
                    ('Kite',       'Творчий A4',         80,  'м''яка',  'Україна', 'порожньо'),
                    ('Kite',       'Студентський',       192, 'тверда',  'Україна', 'лінійка'),
                    ('Buromax',    'Classic A5',         96,  'м''яка',  'Україна', 'клітинка'),
                    ('Buromax',    'Jobmax Hard',        128, 'тверда',  'Україна', 'лінійка'),
                    ('Canson',     'Sketchbook',         96,  'тверда',  'Франція', 'порожньо'),
                    ('Fabriano',   'Venezia Sketchbook', 60,  'тверда',  'Італія',  'порожньо'),
                    ('Fabriano',   'EcoQua',             40,  'м''яка',  'Італія',  'лінійка')
                """);
                System.out.println("📦 Тестові дані додано до таблиці notebooks.");
            }
        }
    }
}
