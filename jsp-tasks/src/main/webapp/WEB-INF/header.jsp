<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="uk">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width,initial-scale=1">
  <title>${param.title} — JSP Tasks</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<nav class="top-nav">
  <a class="nav-brand" href="${pageContext.request.contextPath}/">☕ JSP TASKS</a>
  <div class="nav-links">
    <a class="nav-link ${param.page eq 'time'   ? 'active':''}" href="${pageContext.request.contextPath}/time.jsp">01 Час</a>
    <a class="nav-link ${param.page eq 'timer'  ? 'active':''}" href="${pageContext.request.contextPath}/timer.jsp">02 Таймер</a>
    <a class="nav-link ${param.page eq 'quotes' ? 'active':''}" href="${pageContext.request.contextPath}/quotes.jsp">03–08 Цитати</a>
  </div>
</nav>
