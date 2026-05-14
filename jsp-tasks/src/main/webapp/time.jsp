<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.time.LocalDateTime, java.time.format.DateTimeFormatter" %>
<%@ include file="/WEB-INF/header.jsp" %>

<%-- Завдання 1: серверний час при завантаженні сторінки --%>
<%
    LocalDateTime now = LocalDateTime.now();
    String serverTime = now.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    String serverDate = now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy",
                        new java.util.Locale("uk")));
%>

<div class="page-wrap fade-in">
  <span class="label">Завдання 01</span>
  <h1>Час і дата</h1>
  <div class="accent-bar"></div>

  <div class="card" style="text-align:center;padding:3rem 2rem">
    <%-- Серверний час зі scriptlet --%>
    <div style="font-family:var(--mono);font-size:.72rem;color:var(--muted);margin-bottom:.5rem;letter-spacing:.1em">
      СЕРВЕРНИЙ ЧАС (JSP)
    </div>
    <div class="clock-display" id="serverClock"><%= serverTime %></div>
    <div class="date-display"><%= serverDate %></div>
  </div>

  <div class="card" style="text-align:center;padding:2.5rem 2rem">
    <div style="font-family:var(--mono);font-size:.72rem;color:var(--muted);margin-bottom:.5rem;letter-spacing:.1em">
      КЛІЄНТСЬКИЙ ЧАС (JavaScript)
    </div>
    <div class="clock-display" id="clock">--:--:--</div>
    <div class="date-display" id="dateStr"></div>
  </div>

  <p style="color:var(--muted);font-size:.83rem;text-align:center">
    Серверний час встановлено при завантаженні JSP-сторінки.
    Клієнтський оновлюється щосекунди через JavaScript.
  </p>
</div>

<script>
const DAYS   = ['неділя','понеділок','вівторок','середа','четвер','п\'ятниця','субота'];
const MONTHS = ['січня','лютого','березня','квітня','травня','червня',
                'липня','серпня','вересня','жовтня','листопада','грудня'];

function pad(n){ return String(n).padStart(2,'0'); }

function tick(){
  const d = new Date();
  document.getElementById('clock').textContent =
    pad(d.getHours()) + ':' + pad(d.getMinutes()) + ':' + pad(d.getSeconds());
  document.getElementById('dateStr').textContent =
    DAYS[d.getDay()] + ', ' + d.getDate() + ' ' + MONTHS[d.getMonth()] + ' ' + d.getFullYear();
}
tick();
setInterval(tick, 1000);
</script>
</body></html>
