<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="/WEB-INF/header.jsp" %>
<div class="page-wrap fade-in">
  <span class="label">Курс: Мова програмування Java</span>
  <h1>JavaServer Pages</h1>
  <div class="accent-bar"></div>
  <p style="color:var(--muted);margin-bottom:2rem">8 практичних завдань з JSP, JSTL та сесіями</p>

  <div style="display:grid;grid-template-columns:repeat(auto-fill,minmax(260px,1fr));gap:1rem">

    <a href="time.jsp" style="text-decoration:none">
      <div class="card" style="transition:border-color .2s,transform .15s;cursor:pointer" onmouseover="this.style.borderColor='var(--accent)';this.style.transform='translateY(-2px)'" onmouseout="this.style.borderColor='var(--border)';this.style.transform=''">
        <div class="badge badge-yellow" style="margin-bottom:.8rem">ЗАВДАННЯ 01</div>
        <div style="font-family:var(--serif);font-size:1.1rem;margin-bottom:.4rem">Поточний час і дата</div>
        <div style="font-size:.83rem;color:var(--muted)">Відображення серверного часу, що оновлюється щосекунди</div>
      </div>
    </a>

    <a href="timer.jsp" style="text-decoration:none">
      <div class="card" style="transition:border-color .2s,transform .15s;cursor:pointer" onmouseover="this.style.borderColor='var(--accent)';this.style.transform='translateY(-2px)'" onmouseout="this.style.borderColor='var(--border)';this.style.transform=''">
        <div class="badge badge-yellow" style="margin-bottom:.8rem">ЗАВДАННЯ 02</div>
        <div style="font-family:var(--serif);font-size:1.1rem;margin-bottom:.4rem">Таймер зворотнього відліку</div>
        <div style="font-size:.83rem;color:var(--muted)">Введіть час — запускайте таймер із кнопкою</div>
      </div>
    </a>

    <a href="quotes.jsp" style="text-decoration:none">
      <div class="card" style="transition:border-color .2s,transform .15s;cursor:pointer" onmouseover="this.style.borderColor='var(--accent)';this.style.transform='translateY(-2px)'" onmouseout="this.style.borderColor='var(--border)';this.style.transform=''">
        <div class="badge badge-blue" style="margin-bottom:.8rem">ЗАВДАННЯ 03–08</div>
        <div style="font-family:var(--serif);font-size:1.1rem;margin-bottom:.4rem">Цитатник</div>
        <div style="font-size:.83rem;color:var(--muted)">Випадкові цитати, пошук, категорії, CRUD власних цитат</div>
      </div>
    </a>

  </div>
</div>
</body></html>
