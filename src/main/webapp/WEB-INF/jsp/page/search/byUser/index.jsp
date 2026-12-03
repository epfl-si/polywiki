<%@ page import="ch.epfl.kis.polywiki.util.*"%>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<form action="${pageContext.request.contextPath}/private/page/search/byUser.go" id="searchByUserForm">
  <p>
    <a:message key="wiki.my.search"/> : <input type="text" name="q" value="${q}" id="searchByUserQ"> <input type="submit" value=" Go! " id="searchByUserSubmitButton">
  </p>
</form>
<a:countMessage singular="search.list.singular" plural="search.list.plural" />
<a:lister>
  <c:forEach items="${a6Objects}" var="page">
    <%
      Formatter.printPageListing(pageContext);
    %>
    </c:forEach>
  <a:listerPages />
</a:lister>