package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

public class MultiplicationServlet extends HttpServlet {

    // GET — показати форму введення
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        res.setContentType("text/html;charset=UTF-8");
        PrintWriter out = res.getWriter();

        String body = """
            <h1>Таблиця множення</h1>
            <p style="color:var(--muted);margin-bottom:2rem">Завдання 2 — Введіть число від 1 до 100</p>

            <div class="card">
              <form method="post" action="/multiply">
                <label class="label">Число для таблиці множення</label>
                <input type="number" name="num" min="1" max="100"
                       placeholder="Введіть число..." required autofocus>
                <button class="btn" type="submit">Побудувати таблицю →</button>
              </form>
            </div>
            """;

        out.println(HtmlHelper.page("Таблиця множення", body));
    }

    // POST — показати таблицю
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        res.setContentType("text/html;charset=UTF-8");
        req.setCharacterEncoding("UTF-8");
        PrintWriter out = res.getWriter();

        String numStr = req.getParameter("num");
        int n;

        try {
            n = Integer.parseInt(numStr);
            if (n < 1 || n > 100) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            String body = """
                <h1>Таблиця множення</h1>
                <div class="card">
                  <p class="error">❌ Введіть ціле число від 1 до 100.</p>
                  <a href="/multiply" class="btn secondary">← Назад</a>
                </div>
                """;
            out.println(HtmlHelper.page("Помилка", body));
            return;
        }

        // Будуємо таблицю
        StringBuilder rows = new StringBuilder();
        for (int i = 1; i <= 10; i++) {
            rows.append("""
                <tr>
                  <td>%d</td>
                  <td style="color:var(--muted)">×</td>
                  <td>%d</td>
                  <td style="color:var(--muted)">=</td>
                  <td style="color:var(--accent);font-weight:700">%d</td>
                </tr>
                """.formatted(n, i, n * i));
        }

        String body = """
            <h1>Таблиця множення</h1>
            <p style="color:var(--muted);margin-bottom:2rem">
              Таблиця множення для числа
              <span style="color:var(--accent);font-weight:700">%d</span>
            </p>

            <div class="card">
              <table>
                <thead><tr><th>Число</th><th></th><th>Множник</th><th></th><th>Результат</th></tr></thead>
                <tbody>%s</tbody>
              </table>
            </div>

            <div style="display:flex;gap:.8rem;margin-top:1rem">
              <a href="/multiply" class="btn secondary">← Нове число</a>
              <a href="/" class="btn secondary">🏠 Головна</a>
            </div>
            """.formatted(n, rows);

        out.println(HtmlHelper.page("Таблиця × " + n, body));
    }
}
