package ui;

import dao.NotebookDao;
import db.DatabaseManager;
import model.Notebook;

import java.sql.SQLException;
import java.util.*;

/**
 * Консольний інтерфейс додатку "Блокноти".
 * Об'єднує завдання 2, 3, 4, 5.
 */
public class App {

    private static final DatabaseManager dbManager = new DatabaseManager();
    private static NotebookDao dao;
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        printBanner();
        try {
            // Автопідключення при старті
            dbManager.connect();
            dao = new NotebookDao(dbManager.getConnection());

            boolean running = true;
            while (running) {
                printMenu();
                String choice = sc.nextLine().trim();
                System.out.println();
                running = handleChoice(choice);
            }
        } catch (SQLException e) {
            System.out.println("❌ Помилка БД: " + e.getMessage());
        } finally {
            try { dbManager.disconnect(); } catch (SQLException ignored) {}
        }
    }

    // ── Головне меню ──────────────────────────────────────────────
    private static void printMenu() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("  📓 БЛОКНОТИ — головне меню");
        System.out.println("═".repeat(60));
        System.out.println("  ── Підключення ─────────────────────────");
        System.out.println("   1. Підключитися до БД");
        System.out.println("   2. Від'єднатися від БД");
        System.out.println("  ── Завдання 2: Перегляд ─────────────────");
        System.out.println("   3. Показати всі блокноти");
        System.out.println("   4. Показати всі країни виробники");
        System.out.println("   5. Кількість блокнотів по країнах");
        System.out.println("   6. Кількість блокнотів по виробниках");
        System.out.println("  ── Завдання 3: Аналітика ────────────────");
        System.out.println("   7. Країна з найбільшою кількістю");
        System.out.println("   8. Країна з найменшою кількістю");
        System.out.println("   9. Виробник з найбільшою кількістю");
        System.out.println("  10. Виробник з найменшою кількістю");
        System.out.println("  11. Всі блокноти з твердою обкладинкою");
        System.out.println("  12. Всі блокноти з м'якою обкладинкою");
        System.out.println("  ── Завдання 4: Фільтри ──────────────────");
        System.out.println("  13. Блокноти конкретної країни");
        System.out.println("  14. Фільтр по стилю сторінки");
        System.out.println("  15. Фільтр по кількості сторінок");
        System.out.println("  ── Завдання 5: Редагування ──────────────");
        System.out.println("  16. Додати блокнот");
        System.out.println("  17. Видалити блокнот");
        System.out.println("  18. Оновити блокнот");
        System.out.println("─".repeat(60));
        System.out.println("   0. Вихід");
        System.out.print("▶ Ваш вибір: ");
    }

    private static boolean handleChoice(String choice) throws SQLException {
        if (!dbManager.isConnected() && !choice.equals("1") && !choice.equals("0")) {
            System.out.println("⚠️  Спочатку підключіться до БД (пункт 1).");
            return true;
        }
        switch (choice) {
            case "1"  -> { dbManager.connect(); dao = new NotebookDao(dbManager.getConnection()); }
            case "2"  -> dbManager.disconnect();
            case "3"  -> showAll();
            case "4"  -> showCountries();
            case "5"  -> showCountByCountry();
            case "6"  -> showCountByBrand();
            case "7"  -> System.out.println("🏆 Країна з найбільшою кількістю: " + dao.countryWithMost());
            case "8"  -> System.out.println("📉 Країна з найменшою кількістю: "  + dao.countryWithLeast());
            case "9"  -> System.out.println("🏆 Виробник з найбільшою кількістю: " + dao.brandWithMost());
            case "10" -> System.out.println("📉 Виробник з найменшою кількістю: "  + dao.brandWithLeast());
            case "11" -> showList("📗 Блокноти з ТВЕРДОЮ обкладинкою:", dao.findHardcover());
            case "12" -> showList("📘 Блокноти з М'ЯКОЮ обкладинкою:", dao.findSoftcover());
            case "13" -> filterByCountry();
            case "14" -> filterByPageStyle();
            case "15" -> filterByPages();
            case "16" -> insertNotebook();
            case "17" -> deleteNotebook();
            case "18" -> updateNotebook();
            case "0"  -> { System.out.println("👋 До побачення!"); return false; }
            default   -> System.out.println("⚠️  Невірний вибір.");
        }
        return true;
    }

    // ── Завдання 2 ────────────────────────────────────────────────

    private static void showAll() throws SQLException {
        List<Notebook> list = dao.findAll();
        System.out.println("\n📓 УСІ БЛОКНОТИ (" + list.size() + " шт.):");
        printHeader();
        list.forEach(nb -> System.out.println(nb));
        System.out.println("─".repeat(85));
    }

    private static void showCountries() throws SQLException {
        List<String> countries = dao.findAllCountries();
        System.out.println("\n🌍 КРАЇНИ ВИРОБНИКИ (" + countries.size() + "):");
        countries.forEach(c -> System.out.println("  • " + c));
    }

    private static void showCountByCountry() throws SQLException {
        System.out.println("\n🌍 КІЛЬКІСТЬ БЛОКНОТІВ ПО КРАЇНАХ:");
        System.out.printf("  %-15s │ %s%n", "Країна", "Кількість");
        System.out.println("  " + "─".repeat(28));
        dao.countByCountry().forEach((country, cnt) ->
                System.out.printf("  %-15s │ %d%n", country, cnt));
    }

    private static void showCountByBrand() throws SQLException {
        System.out.println("\n🏭 КІЛЬКІСТЬ БЛОКНОТІВ ПО ВИРОБНИКАХ:");
        System.out.printf("  %-15s │ %s%n", "Виробник", "Кількість");
        System.out.println("  " + "─".repeat(28));
        dao.countByBrand().forEach((brand, cnt) ->
                System.out.printf("  %-15s │ %d%n", brand, cnt));
    }

    // ── Завдання 4: Фільтри ───────────────────────────────────────

    private static void filterByCountry() throws SQLException {
        System.out.print("🌍 Введіть країну: ");
        String country = sc.nextLine().trim();
        showList("📦 Блокноти з країни «" + country + "»:", dao.findByCountry(country));
    }

    private static void filterByPageStyle() throws SQLException {
        System.out.println("📄 Оберіть стиль сторінки:");
        System.out.println("  1. клітинка");
        System.out.println("  2. лінійка");
        System.out.println("  3. порожньо");
        System.out.print("▶ Вибір: ");
        String[] styles = {"клітинка", "лінійка", "порожньо"};
        try {
            int idx = Integer.parseInt(sc.nextLine().trim()) - 1;
            if (idx < 0 || idx > 2) { System.out.println("❌ Невірний вибір."); return; }
            String style = styles[idx];
            showList("📄 Блокноти зі стилем «" + style + "»:", dao.findByPageStyle(style));
        } catch (NumberFormatException e) {
            System.out.println("❌ Введіть число від 1 до 3.");
        }
    }

    private static void filterByPages() throws SQLException {
        try {
            System.out.print("📏 Мінімальна кількість сторінок: ");
            int min = Integer.parseInt(sc.nextLine().trim());
            System.out.print("📏 Максимальна кількість сторінок: ");
            int max = Integer.parseInt(sc.nextLine().trim());
            showList("📏 Блокноти від " + min + " до " + max + " сторінок:",
                    dao.findByPagesRange(min, max));
        } catch (NumberFormatException e) {
            System.out.println("❌ Введіть ціле число.");
        }
    }

    // ── Завдання 5: CRUD ──────────────────────────────────────────

    private static void insertNotebook() throws SQLException {
        System.out.println("\n➕ ДОДАВАННЯ НОВОГО БЛОКНОТА");
        System.out.print("  Виробник:      "); String brand  = sc.nextLine().trim();
        System.out.print("  Назва:         "); String name   = sc.nextLine().trim();

        int pages = 0;
        while (pages <= 0) {
            System.out.print("  Кількість стор: ");
            try { pages = Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("  ❌ Введіть ціле число."); }
        }

        String coverType = chooseCoverType();
        System.out.print("  Країна:        "); String country = sc.nextLine().trim();
        String pageStyle = choosePageStyle();

        Notebook nb = new Notebook(brand, name, pages, coverType, country, pageStyle);
        int newId = dao.insert(nb);
        System.out.println("✅ Блокнот додано з ID = " + newId);
    }

    private static void deleteNotebook() throws SQLException {
        System.out.print("\n🗑️  Введіть ID блокнота для видалення: ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            Optional<Notebook> nb = dao.findById(id);
            if (nb.isEmpty()) { System.out.println("❌ Блокнот з ID=" + id + " не знайдено."); return; }
            System.out.println("  Буде видалено: " + nb.get().getBrand() + " – " + nb.get().getName());
            System.out.print("  Підтвердити? (y/n): ");
            if ("y".equalsIgnoreCase(sc.nextLine().trim())) {
                System.out.println(dao.delete(id) ? "✅ Видалено." : "❌ Помилка видалення.");
            } else {
                System.out.println("↩️  Скасовано.");
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Введіть ціле число.");
        }
    }

    private static void updateNotebook() throws SQLException {
        System.out.print("\n✏️  Введіть ID блокнота для оновлення: ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            Optional<Notebook> existing = dao.findById(id);
            if (existing.isEmpty()) { System.out.println("❌ Блокнот з ID=" + id + " не знайдено."); return; }

            Notebook nb = existing.get();
            System.out.println("  Поточні дані: " + nb);
            System.out.println("  (Enter — залишити без змін)");

            System.out.print("  Виробник [" + nb.getBrand() + "]: ");
            String v = sc.nextLine().trim(); if (!v.isEmpty()) nb.setBrand(v);

            System.out.print("  Назва [" + nb.getName() + "]: ");
            v = sc.nextLine().trim(); if (!v.isEmpty()) nb.setName(v);

            System.out.print("  Кількість стор [" + nb.getPages() + "]: ");
            v = sc.nextLine().trim();
            if (!v.isEmpty()) { try { nb.setPages(Integer.parseInt(v)); } catch (NumberFormatException e) { System.out.println("  ⚠ Некоректне число, залишено старе."); }}

            System.out.print("  Обкладинка [" + nb.getCoverType() + "] (1=тверда/2=м'яка/Enter=без змін): ");
            v = sc.nextLine().trim();
            if (v.equals("1")) nb.setCoverType("тверда");
            else if (v.equals("2")) nb.setCoverType("м'яка");

            System.out.print("  Країна [" + nb.getCountry() + "]: ");
            v = sc.nextLine().trim(); if (!v.isEmpty()) nb.setCountry(v);

            System.out.print("  Стиль сторінки [" + nb.getPageStyle() + "] (1=клітинка/2=лінійка/3=порожньо/Enter=без змін): ");
            v = sc.nextLine().trim();
            if (v.equals("1")) nb.setPageStyle("клітинка");
            else if (v.equals("2")) nb.setPageStyle("лінійка");
            else if (v.equals("3")) nb.setPageStyle("порожньо");

            System.out.println(dao.update(nb) ? "✅ Блокнот оновлено." : "❌ Помилка оновлення.");
        } catch (NumberFormatException e) {
            System.out.println("❌ Введіть ціле число.");
        }
    }

    // ── Допоміжні методи ──────────────────────────────────────────

    private static String chooseCoverType() {
        while (true) {
            System.out.print("  Обкладинка (1=тверда / 2=м'яка): ");
            String v = sc.nextLine().trim();
            if (v.equals("1")) return "тверда";
            if (v.equals("2")) return "м'яка";
            System.out.println("  ❌ Введіть 1 або 2.");
        }
    }

    private static String choosePageStyle() {
        while (true) {
            System.out.print("  Стиль сторінки (1=клітинка / 2=лінійка / 3=порожньо): ");
            String v = sc.nextLine().trim();
            if (v.equals("1")) return "клітинка";
            if (v.equals("2")) return "лінійка";
            if (v.equals("3")) return "порожньо";
            System.out.println("  ❌ Введіть 1, 2 або 3.");
        }
    }

    private static void showList(String title, List<Notebook> list) {
        System.out.println("\n" + title + " (" + list.size() + " шт.)");
        if (list.isEmpty()) { System.out.println("  (порожньо)"); return; }
        printHeader();
        list.forEach(nb -> System.out.println(nb));
        System.out.println("─".repeat(85));
    }

    private static void printHeader() {
        System.out.println("─".repeat(85));
        System.out.printf("%-4s│ %-14s│ %-20s│ %5s│ %-8s│ %-12s│ %s%n",
                "ID", "Виробник", "Назва", "Стор", "Обкл.", "Країна", "Стиль");
        System.out.println("─".repeat(85));
    }

    private static void printBanner() {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║       📓 БАЗА ДАНИХ БЛОКНОТІВ                ║");
        System.out.println("║  Завдання 1-5 | SQLite + JDBC                ║");
        System.out.println("╚══════════════════════════════════════════════╝");
    }
}
