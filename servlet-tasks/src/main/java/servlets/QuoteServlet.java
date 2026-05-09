package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

public class QuoteServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        res.setContentType("text/html;charset=UTF-8");
        PrintWriter out = res.getWriter();

        String body = """
            <h1>Цитата дня</h1>
            <p style="color:var(--muted);margin-bottom:2rem">Завдання 1 — Сервлет-цитатник</p>

            <div class="card">
              <blockquote>
                Any fool can write code that a computer can understand.
                Good programmers write code that humans can understand.
                <cite>— Martin Fowler</cite>
              </blockquote>
            </div>

            <div class="card" style="margin-top:1.5rem">
              <h2>Про автора</h2>
              <p style="color:var(--muted);line-height:1.7;margin-top:.5rem">
                <strong style="color:var(--text)">Мартін Фаулер</strong> — британський програміст,
                автор та спікер у сфері розробки програмного забезпечення. Відомий своїми роботами
                з рефакторингу, патернів проектування та екстремального програмування.
                Головний науковий директор у <strong style="color:var(--accent)">ThoughtWorks</strong>.
              </p>
            </div>
            """;

        out.println(HtmlHelper.page("Цитата Мартіна Фаулера", body));
    }
}
