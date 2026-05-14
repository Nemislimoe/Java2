package dao;

import model.Notebook;
import java.sql.*;
import java.util.*;

/**
 * Data Access Object — всі операції з таблицею notebooks.
 * Завдання 2: базові запити
 * Завдання 3: агрегатні функції та фільтри по обкладинці
 * Завдання 4: фільтри по країні, стилю сторінки, кількості сторінок
 * Завдання 5: INSERT, DELETE, UPDATE
 */
public class NotebookDao {

    private final Connection conn;

    public NotebookDao(Connection conn) {
        this.conn = conn;
    }

    // ═══════════════════════════════════════════════════════════════
    // ЗАВДАННЯ 2: Базові запити
    // ═══════════════════════════════════════════════════════════════

    /** Відображення всього вмісту таблиці */
    public List<Notebook> findAll() throws SQLException {
        List<Notebook> list = new ArrayList<>();
        String sql = "SELECT * FROM notebooks ORDER BY id";
        try (Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    /** Показати всі країни виробники (унікальні) */
    public List<String> findAllCountries() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT country FROM notebooks ORDER BY country";
        try (Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) list.add(rs.getString("country"));
        }
        return list;
    }

    /** Країна → кількість блокнотів */
    public Map<String, Integer> countByCountry() throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT country, COUNT(*) AS cnt FROM notebooks GROUP BY country ORDER BY cnt DESC";
        try (Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) map.put(rs.getString("country"), rs.getInt("cnt"));
        }
        return map;
    }

    /** Виробник → кількість блокнотів */
    public Map<String, Integer> countByBrand() throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT brand, COUNT(*) AS cnt FROM notebooks GROUP BY brand ORDER BY cnt DESC";
        try (Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) map.put(rs.getString("brand"), rs.getInt("cnt"));
        }
        return map;
    }

    // ═══════════════════════════════════════════════════════════════
    // ЗАВДАННЯ 3: Агрегатні функції + фільтр по обкладинці
    // ═══════════════════════════════════════════════════════════════

    /** Країна з НАЙБІЛЬШОЮ кількістю блокнотів */
    public String countryWithMost() throws SQLException {
        String sql = """
            SELECT country FROM notebooks
            GROUP BY country ORDER BY COUNT(*) DESC LIMIT 1
        """;
        return queryFirstString(sql, "country");
    }

    /** Країна з НАЙМЕНШОЮ кількістю блокнотів */
    public String countryWithLeast() throws SQLException {
        String sql = """
            SELECT country FROM notebooks
            GROUP BY country ORDER BY COUNT(*) ASC LIMIT 1
        """;
        return queryFirstString(sql, "country");
    }

    /** Виробник з НАЙБІЛЬШОЮ кількістю блокнотів */
    public String brandWithMost() throws SQLException {
        String sql = """
            SELECT brand FROM notebooks
            GROUP BY brand ORDER BY COUNT(*) DESC LIMIT 1
        """;
        return queryFirstString(sql, "brand");
    }

    /** Виробник з НАЙМЕНШОЮ кількістю блокнотів */
    public String brandWithLeast() throws SQLException {
        String sql = """
            SELECT brand FROM notebooks
            GROUP BY brand ORDER BY COUNT(*) ASC LIMIT 1
        """;
        return queryFirstString(sql, "brand");
    }

    /** Всі блокноти з твердою обкладинкою */
    public List<Notebook> findHardcover() throws SQLException {
        return findByCover("тверда");
    }

    /** Всі блокноти з м'якою обкладинкою */
    public List<Notebook> findSoftcover() throws SQLException {
        return findByCover("м'яка");
    }

    private List<Notebook> findByCover(String coverType) throws SQLException {
        List<Notebook> list = new ArrayList<>();
        String sql = "SELECT * FROM notebooks WHERE cover_type = ? ORDER BY brand";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, coverType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    // ═══════════════════════════════════════════════════════════════
    // ЗАВДАННЯ 4: Фільтри по країні, стилю, кількості сторінок
    // ═══════════════════════════════════════════════════════════════

    /** Всі блокноти конкретної країни */
    public List<Notebook> findByCountry(String country) throws SQLException {
        List<Notebook> list = new ArrayList<>();
        String sql = "SELECT * FROM notebooks WHERE LOWER(country) = LOWER(?) ORDER BY brand";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, country);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** Фільтр по зовнішньому вигляду сторінки: клітинка / лінійка / порожньо */
    public List<Notebook> findByPageStyle(String style) throws SQLException {
        List<Notebook> list = new ArrayList<>();
        String sql = "SELECT * FROM notebooks WHERE page_style = ? ORDER BY brand";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, style);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    /** Фільтр по кількості сторінок: від minPages до maxPages включно */
    public List<Notebook> findByPagesRange(int minPages, int maxPages) throws SQLException {
        List<Notebook> list = new ArrayList<>();
        String sql = "SELECT * FROM notebooks WHERE pages BETWEEN ? AND ? ORDER BY pages";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, minPages);
            ps.setInt(2, maxPages);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    // ═══════════════════════════════════════════════════════════════
    // ЗАВДАННЯ 5: INSERT, DELETE, UPDATE
    // ═══════════════════════════════════════════════════════════════

    /** Додавання нового блокнота */
    public int insert(Notebook nb) throws SQLException {
        String sql = """
            INSERT INTO notebooks (brand, name, pages, cover_type, country, page_style)
            VALUES (?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nb.getBrand());
            ps.setString(2, nb.getName());
            ps.setInt(3,    nb.getPages());
            ps.setString(4, nb.getCoverType());
            ps.setString(5, nb.getCountry());
            ps.setString(6, nb.getPageStyle());
            ps.executeUpdate();
            // Отримання ID останнього вставленого рядка (SQLite-спосіб)
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    /** Видалення блокнота за ID */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM notebooks WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Оновлення блокнота за ID */
    public boolean update(Notebook nb) throws SQLException {
        String sql = """
            UPDATE notebooks SET brand=?, name=?, pages=?, cover_type=?, country=?, page_style=?
            WHERE id=?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nb.getBrand());
            ps.setString(2, nb.getName());
            ps.setInt(3,    nb.getPages());
            ps.setString(4, nb.getCoverType());
            ps.setString(5, nb.getCountry());
            ps.setString(6, nb.getPageStyle());
            ps.setInt(7,    nb.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Пошук блокнота за ID */
    public Optional<Notebook> findById(int id) throws SQLException {
        String sql = "SELECT * FROM notebooks WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    // ── Допоміжні методи ───────────────────────────────────────────

    private Notebook map(ResultSet rs) throws SQLException {
        return new Notebook(
                rs.getInt("id"),
                rs.getString("brand"),
                rs.getString("name"),
                rs.getInt("pages"),
                rs.getString("cover_type"),
                rs.getString("country"),
                rs.getString("page_style")
        );
    }

    private String queryFirstString(String sql, String col) throws SQLException {
        try (Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            return rs.next() ? rs.getString(col) : "—";
        }
    }
}
