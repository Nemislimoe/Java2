package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Гра "Вгадай число":
 *  – Користувач загадує число від 0 до 100.
 *  – Комп'ютер використовує бінарний пошук для вгадування.
 *  – Стан гри зберігається в HTTP-сесії.
 */
public class GuessServlet extends HttpServlet {

    private static final int MIN = 0;
    private static final int MAX = 100;

    // GET — головний екран або скидання гри
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        res.setContentType("text/html;charset=UTF-8");
        PrintWriter out = res.getWriter();

        HttpSession session = req.getSession();

        // Скидання гри
        if ("reset".equals(req.getParameter("action"))) {
            session.removeAttribute("lo");
            session.removeAttribute("hi");
            session.removeAttribute("history");
        }

        // Ініціалізація нової гри
        if (session.getAttribute("lo") == null) {
            session.setAttribute("lo", MIN);
            session.setAttribute("hi", MAX);
            session.setAttribute("history", new ArrayList<String>());
        }

        int lo = (int) session.getAttribute("lo");
        int hi = (int) session.getAttribute("hi");
        @SuppressWarnings("unchecked")
        List<String> history = (List<String>) session.getAttribute("history");

        int guess = (lo + hi) / 2;  // бінарний пошук
        int attempt = history.size() + 1;

        String question;
        if (lo == hi) {
            question = "Число дорівнює " + lo + "?";
        } else {
            question = "Число більше, ніж " + (guess - 1) + "?";
        }

        // Будуємо список попередніх спроб
        StringBuilder historyHtml = new StringBuilder();
        if (!history.isEmpty()) {
            historyHtml.append("<ul class='guess-history'>");
            for (String h : history) {
                historyHtml.append("<li>").append(h).append("</li>");
            }
            historyHtml.append("</ul>");
        }

        String buttons;
        if (lo == hi) {
            // Фінальна відповідь
            buttons = """
                <form method="post">
                  <input type="hidden" name="answer" value="yes">
                  <button class="btn" type="submit" style="margin-bottom:.5rem;width:100%%">
                    ✅ Так, ти вгадав!
                  </button>
                </form>
                <a href="/guess?action=reset" class="btn danger" style="display:block;text-align:center">
                  ❌ Ні, почати знову
                </a>
                """;
        } else {
            buttons = """
                <form method="post" style="display:grid;grid-template-columns:1fr 1fr;gap:.8rem">
                  <input type="hidden" name="guess" value="%d">
                  <button class="btn" name="answer" value="yes" type="submit">✅ Так</button>
                  <button class="btn danger" name="answer" value="no" type="submit">❌ Ні</button>
                </form>
                """.formatted(guess);
        }

        String body = """
            <h1>Вгадай число</h1>
            <p style="color:var(--muted);margin-bottom:2rem">
              Загадайте число від <strong style="color:var(--text)">0</strong>
              до <strong style="color:var(--text)">100</strong> — і нікому не говоріть!
              Комп'ютер вгадає за допомогою бінарного пошуку.
            </p>

            %s

            <div class="card">
              <div class="guess-box">
                <span class="badge blue" style="margin-left:0;margin-bottom:1rem">Спроба № %d</span>
                <span class="guess-number">%d</span>
                <p class="guess-hint">%s</p>
                %s
              </div>
            </div>

            <div style="text-align:right;margin-top:1rem">
              <a href="/guess?action=reset" class="btn secondary">🔄 Нова гра</a>
            </div>
            """.formatted(historyHtml, attempt, guess, question, buttons);

        out.println(HtmlHelper.page("Вгадай число", body));
    }

    // POST — обробка відповіді Так/Ні
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();

        int lo = (int) session.getAttribute("lo");
        int hi = (int) session.getAttribute("hi");
        @SuppressWarnings("unchecked")
        List<String> history = (List<String>) session.getAttribute("history");

        String answer = req.getParameter("answer");
        int guess;

        try {
            guess = Integer.parseInt(req.getParameter("guess"));
        } catch (NumberFormatException e) {
            guess = (lo + hi) / 2;
        }

        if ("yes".equals(answer)) {
            if (lo == hi) {
                // Вгадали!
                history.add("✅ Число дорівнює " + lo + " — ВГАДАНО!");
                session.setAttribute("history", history);

                // Екран перемоги
                res.setContentType("text/html;charset=UTF-8");
                PrintWriter out = res.getWriter();

                StringBuilder histHtml = new StringBuilder("<ul class='guess-history'>");
                for (String h : history) histHtml.append("<li>").append(h).append("</li>");
                histHtml.append("</ul>");

                String body = """
                    <h1>🎉 Вгадав!</h1>
                    <div class="card" style="text-align:center">
                      <span class="guess-number" style="color:var(--green)">%d</span>
                      <p class="guess-hint success">Комп'ютер вгадав за %d %s!</p>
                      %s
                      <a href="/guess?action=reset" class="btn" style="margin-top:1rem">
                        🔄 Зіграти ще раз
                      </a>
                    </div>
                    """.formatted(lo, history.size(),
                        history.size() == 1 ? "спробу" : "спроби", histHtml);

                out.println(HtmlHelper.page("Вгадав!", body));
                session.removeAttribute("lo");
                session.removeAttribute("hi");
                session.removeAttribute("history");
                return;
            }
            // Число більше — звужуємо діапазон вгору
            history.add("✅ Більше за " + (guess - 1));
            session.setAttribute("lo", guess + 1);
        } else {
            // Число менше або рівне — звужуємо діапазон вниз
            history.add("❌ Не більше за " + (guess - 1));
            session.setAttribute("hi", guess);
        }

        session.setAttribute("history", history);
        res.sendRedirect("/guess");
    }
}
