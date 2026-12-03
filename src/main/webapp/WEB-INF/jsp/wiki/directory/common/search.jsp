<%@ taglib uri="/tags/polywiki" prefix="a" %>
<form action="${pageContext.request.contextPath}/public/wiki/directory/search.go">
<p>
  <a:message key="wiki.directory.search" /> : <input type="text" id="directorySearch" name="q" value="${q}" /> <input type="submit" id="directorySearchSubmit" value=" Go! " />
</p>
</form>
<script type="text/javascript">
  document.directorySearch.q.focus();
</script>