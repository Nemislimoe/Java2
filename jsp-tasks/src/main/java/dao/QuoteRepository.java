package dao;

import model.Quote;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Сховище цитат у пам'яті (application scope).
 * Завдання 3–8: повний набір операцій.
 */
public class QuoteRepository {

    private final List<Quote> quotes = Collections.synchronizedList(new ArrayList<>());
    private final AtomicInteger idSeq = new AtomicInteger(1);

    public static final List<String> CATEGORIES = List.of(
            "Освіта", "Особистий розвиток", "Відносини", "Історія"
    );

    public QuoteRepository() {
        seed();
    }

    // ── Seed data ──────────────────────────────────────────────────
    private void seed() {
        add("Освіта", "Навчання — це не заповнення відра, а запалювання вогню.", "Вільям Єйтс");
        add("Освіта", "Той, хто відкриває школу — закриває тюрму.", "Віктор Гюго");
        add("Освіта", "Освіта — найкраща підготовка до старості.", "Арістотель");
        add("Освіта", "Вчіться так, ніби вам завжди мало часу.", "Конфуцій");

        add("Особистий розвиток", "Будьте змінами, які ви хочете бачити у світі.", "Маhatma Gandhi");
        add("Особистий розвиток", "Ваш час обмежений, не витрачайте його, живучи чужим життям.", "Стів Джобс");
        add("Особистий розвиток", "Не бійтеся повільно рухатися вперед, бійтеся стояти на місці.", "Китайська мудрість");
        add("Особистий розвиток", "Успіх — це не кінцева точка, а подорож.", "Уїнстон Черчілль");

        add("Відносини", "Найкраще, що ви можете зробити для інших — це розкрити їхній потенціал.", "Johnn Maxwell");
        add("Відносини", "Справжня дружба — рідкісна річ і той, хто нею обдарований, щасливець.", "Томас Аквінський");
        add("Відносини", "Любов — це не те, що ти відчуваєш, а те, що ти робиш.", "Девід Уілкерсон");
        add("Відносини", "Поважайте себе достатньо, щоб піти від того, що вам більше не служить.", "Невідомий");

        add("Історія", "Хто не пам'ятає минулого, приречений пережити його знову.", "Джордж Сантаяна");
        add("Історія", "Народ, який не знає свого минулого, не має майбутнього.", "Михайло Ломоносов");
        add("Історія", "Вся людська мудрість зводиться до двох слів: чекати і сподіватися.", "Олександр Дюма");
        add("Історія", "Найбільший урок, який ми вивчаємо з історії, це те, що ми її не вчимося.", "Георг Гегель");
    }

    private void add(String category, String text, String author) {
        quotes.add(new Quote(idSeq.getAndIncrement(), text, author, category, false));
    }

    // ── Завдання 3: випадкова цитата ──────────────────────────────
    public Quote random() {
        if (quotes.isEmpty()) return null;
        return quotes.get(new Random().nextInt(quotes.size()));
    }

    // ── Завдання 4: випадкова цитата за категорією ─────────────────
    public Quote randomByCategory(String category) {
        List<Quote> filtered = byCategory(category);
        if (filtered.isEmpty()) return null;
        return filtered.get(new Random().nextInt(filtered.size()));
    }

    public List<Quote> byCategory(String category) {
        if (category == null || category.isBlank()) return new ArrayList<>(quotes);
        return quotes.stream()
                .filter(q -> q.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    // ── Завдання 5: пошук за словом ───────────────────────────────
    public List<Quote> search(String word) {
        if (word == null || word.isBlank()) return new ArrayList<>(quotes);
        String lw = word.toLowerCase();
        return quotes.stream()
                .filter(q -> q.getText().toLowerCase().contains(lw)
                          || q.getAuthor().toLowerCase().contains(lw))
                .collect(Collectors.toList());
    }

    // ── Завдання 6: додавання ──────────────────────────────────────
    public Quote insert(String text, String author, String category) {
        Quote q = new Quote(idSeq.getAndIncrement(), text, author, category, true);
        quotes.add(q);
        return q;
    }

    // ── Завдання 7: редагування ───────────────────────────────────
    public boolean update(int id, String text, String author, String category) {
        for (Quote q : quotes) {
            if (q.getId() == id && q.isUserAdded()) {
                q.setText(text);
                q.setAuthor(author);
                q.setCategory(category);
                return true;
            }
        }
        return false;
    }

    // ── Завдання 8: видалення ─────────────────────────────────────
    public boolean delete(int id) {
        return quotes.removeIf(q -> q.getId() == id && q.isUserAdded());
    }

    public Optional<Quote> findById(int id) {
        return quotes.stream().filter(q -> q.getId() == id).findFirst();
    }

    public List<Quote> all() { return new ArrayList<>(quotes); }
}
