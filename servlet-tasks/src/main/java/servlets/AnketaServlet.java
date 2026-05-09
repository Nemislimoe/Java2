package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Анкета — завдання 4, 5, 6, 7 об'єднані в один сервлет.
 *   Завдання 4: ПІБ, телефон, email, вік
 *   Завдання 5: + чекбокс підписки
 *   Завдання 6: + радіокнопки статі
 *   Завдання 7: + повна валідація даних
 */
public class AnketaServlet extends HttpServlet {

    // GET — форма
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        res.setContentType("text/html;charset=UTF-8");
        PrintWriter out = res.getWriter();
        out.println(HtmlHelper.page("Анкета", buildForm(null, null)));
    }

    // POST — обробка та відображення результату
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        res.setContentType("text/html;charset=UTF-8");
        req.setCharacterEncoding("UTF-8");
        PrintWriter out = res.getWriter();

        // Зчитуємо всі поля
        String pib        = req.getParameter("pib");
        String phone      = req.getParameter("phone");
        String email      = req.getParameter("email");
        String ageStr     = req.getParameter("age");
        String gender     = req.getParameter("gender");
        String subscribed = req.getParameter("subscribe");  // null якщо не відмічено

        // ── Завдання 7: Валідація ─────────────────────────────────────────
        Map<String, String> errors = new LinkedHashMap<>();

        // ПІБ: 3+ символи, лише букви та пробіли
        if (pib == null || pib.isBlank()) {
            errors.put("pib", "ПІБ обов'язкове для заповнення");
        } else if (pib.trim().length() < 3) {
            errors.put("pib", "ПІБ повинно містити щонайменше 3 символи");
        } else if (!pib.matches("[\\p{L}\\s'-]+")) {
            errors.put("pib", "ПІБ повинно містити лише букви, пробіли та дефіси");
        }

        // Телефон: формат +380XXXXXXXXX або 0XXXXXXXXX
        if (phone == null || phone.isBlank()) {
            errors.put("phone", "Телефон обов'язковий для заповнення");
        } else if (!phone.matches("(\\+380|0)\\d{9}")) {
            errors.put("phone", "Формат: +380XXXXXXXXX або 0XXXXXXXXX");
        }

        // Email: стандартна перевірка
        if (email == null || email.isBlank()) {
            errors.put("email", "Email обов'язковий для заповнення");
        } else if (!email.matches("^[\\w._%+\\-]+@[\\w.\\-]+\\.[a-zA-Z]{2,}$")) {
            errors.put("email", "Некоректний формат email (приклад: user@gmail.com)");
        }

        // Вік: від 14 до 120
        int age = -1;
        if (ageStr == null || ageStr.isBlank()) {
            errors.put("age", "Вік обов'язковий для заповнення");
        } else {
            try {
                age = Integer.parseInt(ageStr.trim());
                if (age < 14 || age > 120)
                    errors.put("age", "Вік повинен бути від 14 до 120 років");
            } catch (NumberFormatException e) {
                errors.put("age", "Вік повинен бути цілим числом");
            }
        }

        // Стать: обов'язкова
        if (gender == null || gender.isBlank()) {
            errors.put("gender", "Будь ласка, вкажіть стать");
        }

        // Якщо є помилки — повертаємо форму з помилками
        if (!errors.isEmpty()) {
            Map<String, String> vals = new LinkedHashMap<>();
            vals.put("pib",   pib   != null ? pib   : "");
            vals.put("phone", phone != null ? phone : "");
            vals.put("email", email != null ? email : "");
            vals.put("age",   ageStr != null ? ageStr : "");
            vals.put("gender", gender != null ? gender : "");
            vals.put("subscribe", subscribed != null ? "on" : "");
            out.println(HtmlHelper.page("Анкета — помилки", buildForm(errors, vals)));
            return;
        }

        // ── Відображення результату ───────────────────────────────────────
        String genderLabel = switch (gender) {
            case "male"   -> "Чоловік ♂";
            case "female" -> "Жінка ♀";
            default       -> "Інше";
        };
        boolean isSubscribed = "on".equals(subscribed);

        String body = """
            <h1>Анкета заповнена</h1>
            <p style="color:var(--muted);margin-bottom:2rem">
              Завдання 4–7 — дані успішно прийнято та перевірено ✅
            </p>

            <div class="card">
              <h2>Дані користувача</h2>
              <div class="info-grid" style="margin-top:1.2rem">
                <span class="info-key">ПІБ</span>
                <span class="info-val">%s</span>

                <span class="info-key">Телефон</span>
                <span class="info-val">%s</span>

                <span class="info-key">Email</span>
                <span class="info-val">%s</span>

                <span class="info-key">Вік</span>
                <span class="info-val">%d років</span>

                <span class="info-key">Стать</span>
                <span class="info-val">%s</span>

                <span class="info-key">Розсилка</span>
                <span class="info-val %s">%s</span>
              </div>
            </div>

            <div class="card" style="border-color:%s">
              <p style="margin:0;font-size:.95rem">
                %s
                <strong>%s</strong>, ваша анкета успішно збережена!
                %s
              </p>
            </div>

            <div style="display:flex;gap:.8rem;margin-top:1rem">
              <a href="/anketa" class="btn">← Заповнити знову</a>
              <a href="/" class="btn secondary">🏠 Головна</a>
            </div>
            """.formatted(
                pib.trim(), phone.trim(), email.trim(), age,
                genderLabel,
                isSubscribed ? "success" : "",
                isSubscribed ? "✅ Підписано на розсилку" : "❌ Не підписано",
                isSubscribed ? "var(--green)" : "var(--border)",
                isSubscribed ? "📬" : "👋",
                pib.trim().split("\\s+")[0],
                isSubscribed
                    ? "Очікуйте наші новини на поштовій скриньці <strong>" + email + "</strong>."
                    : ""
            );

        out.println(HtmlHelper.page("Анкета — результат", body));
    }

    // ── Будуємо HTML-форму (з помилками або без) ─────────────────────────
    private String buildForm(Map<String, String> errors, Map<String, String> vals) {

        // Хелпер: взяти значення або ""
        java.util.function.BiFunction<String, String, String> val = (map, key) -> {
            if (vals == null) return "";
            return vals.getOrDefault(key, "");
        };

        String pib    = vals != null ? vals.getOrDefault("pib",   "") : "";
        String phone  = vals != null ? vals.getOrDefault("phone", "") : "";
        String email  = vals != null ? vals.getOrDefault("email", "") : "";
        String age    = vals != null ? vals.getOrDefault("age",   "") : "";
        String gender = vals != null ? vals.getOrDefault("gender","") : "";
        String subs   = vals != null ? vals.getOrDefault("subscribe","") : "";

        String err = errors != null
                ? "<div class='card' style='border-color:var(--red);margin-bottom:1.5rem'>"
                  + "<p style='color:var(--red);font-weight:700;margin-bottom:.5rem'>⚠️ Виправте помилки:</p>"
                  + "<ul style='color:var(--red);font-size:.88rem;padding-left:1.2rem;line-height:2'>"
                  + errors.values().stream().map(e -> "<li>" + e + "</li>").reduce("", String::concat)
                  + "</ul></div>"
                : "";

        // Генерація рядка помилки для конкретного поля
        java.util.function.Function<String, String> fieldErr = key ->
            (errors != null && errors.containsKey(key))
                ? "<p class='error'>⚠ " + errors.get(key) + "</p>"
                : "";

        // Радіокнопки статі
        String[] genders = {"male","female","other"};
        String[] gLabels = {"♂ Чоловік","♀ Жінка","⬡ Інше"};
        StringBuilder genderHtml = new StringBuilder("<div style='display:flex;gap:1.5rem;margin-bottom:1rem'>");
        for (int i = 0; i < genders.length; i++) {
            boolean checked = genders[i].equals(gender);
            genderHtml.append("""
                <label class='checkbox-wrap'>
                  <input type='radio' name='gender' value='%s' %s required>
                  %s
                </label>
                """.formatted(genders[i], checked ? "checked" : "", gLabels[i]));
        }
        genderHtml.append("</div>");

        return """
            <h1>Анкета</h1>
            <p style="color:var(--muted);margin-bottom:2rem">
              Завдання 4–7 — Заповніть усі поля коректно
            </p>

            %s

            <div class="card">
              <form method="post" action="/anketa" novalidate>

                <div class="row">
                  <div class="form-group">
                    <label class="label">ПІБ *</label>
                    <input type="text" name="pib" value="%s"
                           placeholder="Іваненко Іван Іванович" maxlength="100">
                    %s
                  </div>
                  <div class="form-group">
                    <label class="label">Телефон *</label>
                    <input type="tel" name="phone" value="%s"
                           placeholder="+380XXXXXXXXX">
                    %s
                  </div>
                </div>

                <div class="row">
                  <div class="form-group">
                    <label class="label">Email *</label>
                    <input type="email" name="email" value="%s"
                           placeholder="user@example.com">
                    %s
                  </div>
                  <div class="form-group">
                    <label class="label">Вік * (14–120)</label>
                    <input type="number" name="age" value="%s"
                           min="14" max="120" placeholder="Ваш вік">
                    %s
                  </div>
                </div>

                <label class="label">Стать *</label>
                %s
                %s

                <hr style="border-color:var(--border);margin:.5rem 0 1rem">

                <label class="checkbox-wrap">
                  <input type="checkbox" name="subscribe" %s>
                  📬 Хочете підписатися на нашу розсилку?
                </label>

                <button class="btn" type="submit" style="width:100%%">
                  Надіслати анкету →
                </button>

              </form>
            </div>
            """.formatted(
                err,
                pib, fieldErr.apply("pib"),
                phone, fieldErr.apply("phone"),
                email, fieldErr.apply("email"),
                age, fieldErr.apply("age"),
                genderHtml, fieldErr.apply("gender"),
                "on".equals(subs) ? "checked" : ""
            );
    }
}
