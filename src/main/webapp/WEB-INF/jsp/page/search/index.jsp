<%@ page import="ch.epfl.kis.polywiki.util.*"%>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<a:countMessage singular="search.list.singular" plural="search.list.plural" />
<a:lister>
  <c:forEach items="${a6Objects}" var="page">
    <%
      Formatter.printPageListing(pageContext);
    %>
    </c:forEach>
  <a:listerPages />
</a:lister>