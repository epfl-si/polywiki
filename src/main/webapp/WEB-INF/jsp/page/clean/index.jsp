<form method="get" action="${pageContext.request.contextPath}/private/page/clean.go">
<input type="hidden" name="id" value="${page.id}"/>
<div style="background:#e1f5cc;padding:10px;color:black;margin-bottom:20px;border:1px solid black">
  <jsp:include page="/WEB-INF/jsp/locale/${a6Locale}/page/clean/index.jsp"/>
</div>
</form>
${clean}