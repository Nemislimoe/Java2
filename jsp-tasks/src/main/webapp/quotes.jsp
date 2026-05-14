<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="dao.QuoteRepository, model.Quote, java.util.*" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/header.jsp" %>

<%
/* ───── Ініціалізація репозиторію ───── */
QuoteRepository repo = (QuoteRepository) application.getAttribute("quoteRepo");

/* ───── Обробка POST-запитів (Завд. 6, 7, 8) ───── */
String actionMsg = null;
String actionType = ""; // success | error

if ("POST".equalsIgnoreCase(request.getMethod())) {
    String action = request.getParameter("action");
    request.setCharacterEncoding("UTF-8");

    if ("add".equals(action)) {                        // Завдання 6 — додати
        String text     = request.getParameter("qText");
        String author   = request.getParameter("qAuthor");
        String category = request.getParameter("qCategory");
        if (text != null && !text.isBlank() && author != null && !author.isBlank()) {
            Quote added = repo.insert(text.trim(), author.trim(), category);
            actionMsg  = "✅ Цитату додано (ID=" + added.getId() + ")";
            actionType = "success";
        } else {
            actionMsg  = "❌ Заповніть текст і автора";
            actionType = "error";
        }
    } else if ("edit".equals(action)) {               // Завдання 7 — редагувати
        try {
            int id      = Integer.parseInt(request.getParameter("qId"));
            String text = request.getParameter("qText");
            String auth = request.getParameter("qAuthor");
            String cat  = request.getParameter("qCategory");
            if (repo.update(id, text.trim(), auth.trim(), cat)) {
                actionMsg  = "✅ Цитату оновлено";
                actionType = "success";
            } else {
                actionMsg  = "❌ Редагування неможливе (лише власні цитати)";
                actionType = "error";
            }
        } catch (Exception e) {
            actionMsg = "❌ Помилка: " + e.getMessage();
            actionType = "error";
        }
    } else if ("delete".equals(action)) {             // Завдання 8 — видалити
        try {
            int id = Integer.parseInt(request.getParameter("qId"));
            if (repo.delete(id)) {
                actionMsg  = "✅ Цитату видалено";
                actionType = "success";
            } else {
                actionMsg  = "❌ Видалення неможливе (лише власні цитати)";
                actionType = "error";
            }
        } catch (Exception e) {
            actionMsg = "❌ Помилка: " + e.getMessage();
            actionType = "error";
        }
    }
    // Після POST — редирект щоб уникнути повторного submit при refresh
    String redirect = response.encodeRedirectURL(
        request.getContextPath() + "/quotes.jsp?msg=" +
        java.net.URLEncoder.encode(actionMsg != null ? actionMsg : "", "UTF-8") +
        "&msgType=" + actionType
    );
    response.sendRedirect(redirect);
    return;
}

/* ───── GET-параметри ───── */
String category  = request.getParameter("cat");     // Завдання 4
String search    = request.getParameter("search");  // Завдання 5
String tab       = request.getParameter("tab");     // random|search|all|add|edit
String msgParam  = request.getParameter("msg");
String msgTypeP  = request.getParameter("msgType");
if (tab == null) tab = "random";

/* ───── Вибрати цитату/список залежно від вкладки ───── */
Quote  randomQuote   = null;
List<Quote> listResult = null;
Quote  editQuote     = null;

if ("random".equals(tab)) {
    // Завдання 3 & 4
    randomQuote = (category != null && !category.isBlank())
                ? repo.randomByCategory(category)
                : repo.random();
} else if ("search".equals(tab)) {
    // Завдання 5
    listResult = repo.search(search);
} else if ("all".equals(tab)) {
    listResult = repo.all();
} else if ("edit".equals(tab)) {
    // Завдання 7 — форма редагування
    try {
        int id = Integer.parseInt(request.getParameter("id"));
        editQuote = repo.findById(id).orElse(null);
    } catch (Exception e) { tab = "all"; listResult = repo.all(); }
}

List<String> cats = QuoteRepository.CATEGORIES;
%>

<div class="page-wrap fade-in">
  <span class="label">Завдання 03–08</span>
  <h1>Цитатник</h1>
  <div class="accent-bar"></div>

  <%-- Повідомлення після POST --%>
  <% if (msgParam != null && !msgParam.isBlank()) { %>
    <div class="alert alert-<%= "success".equals(msgTypeP) ? "success" : "error" %>">
      <%= msgParam %>
    </div>
  <% } %>

  <%-- Вкладки навігації --%>
  <div style="display:flex;gap:.5rem;flex-wrap:wrap;margin-bottom:1.5rem">
    <a href="?tab=random" class="btn <%= "random".equals(tab) ? "" : "secondary" %> sm">🎲 Випадкова</a>
    <a href="?tab=search" class="btn <%= "search".equals(tab) ? "" : "secondary" %> sm">🔍 Пошук</a>
    <a href="?tab=all"    class="btn <%= "all".equals(tab)    ? "" : "secondary" %> sm">📋 Всі цитати</a>
    <a href="?tab=add"    class="btn <%= "add".equals(tab)    ? "" : "secondary" %> sm">➕ Додати</a>
  </div>

  <%-- ══════ ЗАВДАННЯ 3 & 4: Випадкова цитата + категорія ══════ --%>
  <% if ("random".equals(tab)) { %>
    <div class="card">
      <span class="label">Завдання 03–04 — фільтр по категорії</span>
      <form method="get" style="display:flex;gap:.8rem;align-items:flex-end;margin-bottom:1.5rem;flex-wrap:wrap">
        <input type="hidden" name="tab" value="random">
        <div style="flex:1;min-width:180px">
          <span class="label">Категорія</span>
          <select name="cat">
            <option value="">— Всі категорії —</option>
            <% for (String c : cats) { %>
              <option value="<%= c %>" <%= c.equals(category) ? "selected" : "" %>><%= c %></option>
            <% } %>
          </select>
        </div>
        <button class="btn" type="submit" style="margin-bottom:.8rem">🎲 Нова цитата</button>
      </form>

      <% if (randomQuote != null) { %>
        <div class="quote-display fade-in">
          <div class="quote-mark">❝</div>
          <div class="quote-text"><%= randomQuote.getText() %></div>
          <div>
            <span class="quote-author">— <%= randomQuote.getAuthor() %></span>
            <span class="quote-category"><%= randomQuote.getCategory() %></span>
            <% if (randomQuote.isUserAdded()) { %><span class="badge badge-green" style="margin-left:.4rem">Моя</span><% } %>
          </div>
        </div>
      <% } else { %>
        <p style="color:var(--muted)">Цитат у цій категорії немає.</p>
      <% } %>
    </div>

  <%-- ══════ ЗАВДАННЯ 5: Пошук ══════ --%>
  <% } else if ("search".equals(tab)) { %>
    <div class="card">
      <span class="label">Завдання 05 — пошук за словом</span>
      <form method="get" style="display:flex;gap:.8rem;align-items:flex-end;margin-bottom:1.2rem">
        <input type="hidden" name="tab" value="search">
        <div style="flex:1">
          <span class="label">Пошукове слово</span>
          <input type="search" name="search" value="<%= search != null ? search : "" %>" placeholder="Введіть слово...">
        </div>
        <button class="btn" type="submit" style="margin-bottom:.8rem">Знайти</button>
      </form>

      <% if (listResult != null) { %>
        <div style="font-family:var(--mono);font-size:.75rem;color:var(--muted);margin-bottom:1rem">
          Знайдено: <%= listResult.size() %> цитат
        </div>
        <% for (Quote q : listResult) { %>
          <div class="quote-display fade-in" style="margin-bottom:.8rem">
            <div class="quote-mark">❝</div>
            <div class="quote-text" style="font-size:1rem"><%= q.getText() %></div>
            <div>
              <span class="quote-author">— <%= q.getAuthor() %></span>
              <span class="quote-category"><%= q.getCategory() %></span>
            </div>
          </div>
        <% } %>
        <% if (listResult.isEmpty()) { %><p style="color:var(--muted)">Нічого не знайдено.</p><% } %>
      <% } %>
    </div>

  <%-- ══════ Всі цитати (таблиця) з кнопками edit/delete ══════ --%>
  <% } else if ("all".equals(tab)) { %>
    <div class="card">
      <span class="label">Всі цитати — Завдання 07–08 (редагувати/видаляти можна лише власні)</span>
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th><th>Текст</th><th>Автор</th><th>Категорія</th><th>Дії</th>
          </tr>
        </thead>
        <tbody>
          <% for (Quote q : repo.all()) { %>
            <tr>
              <td><span class="badge badge-yellow"><%= q.getId() %></span></td>
              <td style="max-width:280px;font-style:italic;font-size:.85rem"><%= q.getText().length()>80 ? q.getText().substring(0,80)+"…" : q.getText() %></td>
              <td style="font-size:.85rem"><%= q.getAuthor() %></td>
              <td><span class="quote-category" style="margin:0"><%= q.getCategory() %></span></td>
              <td>
                <% if (q.isUserAdded()) { %>
                  <a href="?tab=edit&id=<%= q.getId() %>" class="btn secondary sm">✏️</a>
                  <form method="post" style="display:inline" onsubmit="return confirm('Видалити цитату?')">
                    <input type="hidden" name="action" value="delete">
                    <input type="hidden" name="qId" value="<%= q.getId() %>">
                    <button class="btn danger sm" type="submit">🗑</button>
                  </form>
                <% } else { %>
                  <span style="font-family:var(--mono);font-size:.68rem;color:var(--muted)">вбудована</span>
                <% } %>
              </td>
            </tr>
          <% } %>
        </tbody>
      </table>
    </div>

  <%-- ══════ ЗАВДАННЯ 6: Додати цитату ══════ --%>
  <% } else if ("add".equals(tab)) { %>
    <div class="card" style="max-width:600px">
      <span class="label">Завдання 06 — додавання власної цитати</span>
      <h2 style="margin-bottom:1.2rem">Нова цитата</h2>
      <form method="post">
        <input type="hidden" name="action" value="add">
        <span class="label">Текст цитати *</span>
        <textarea name="qText" placeholder="Введіть текст цитати..." required></textarea>
        <div class="form-row">
          <div>
            <span class="label">Автор *</span>
            <input type="text" name="qAuthor" placeholder="Ім'я автора" required>
          </div>
          <div>
            <span class="label">Категорія</span>
            <select name="qCategory">
              <% for (String c : cats) { %><option value="<%= c %>"><%= c %></option><% } %>
            </select>
          </div>
        </div>
        <button class="btn success" type="submit">➕ Додати цитату</button>
      </form>
    </div>

  <%-- ══════ ЗАВДАННЯ 7: Редагування цитати ══════ --%>
  <% } else if ("edit".equals(tab) && editQuote != null) { %>
    <div class="card" style="max-width:600px">
      <span class="label">Завдання 07 — редагування цитати ID=<%= editQuote.getId() %></span>
      <h2 style="margin-bottom:1.2rem">Редагувати цитату</h2>
      <form method="post">
        <input type="hidden" name="action" value="edit">
        <input type="hidden" name="qId" value="<%= editQuote.getId() %>">
        <span class="label">Текст цитати *</span>
        <textarea name="qText" required><%= editQuote.getText() %></textarea>
        <div class="form-row">
          <div>
            <span class="label">Автор *</span>
            <input type="text" name="qAuthor" value="<%= editQuote.getAuthor() %>" required>
          </div>
          <div>
            <span class="label">Категорія</span>
            <select name="qCategory">
              <% for (String c : cats) { %>
                <option value="<%= c %>" <%= c.equals(editQuote.getCategory()) ? "selected":"" %>><%= c %></option>
              <% } %>
            </select>
          </div>
        </div>
        <div style="display:flex;gap:.8rem">
          <button class="btn" type="submit">💾 Зберегти</button>
          <a href="?tab=all" class="btn secondary">Скасувати</a>
        </div>
      </form>
    </div>
  <% } %>

</div>
</body></html>
