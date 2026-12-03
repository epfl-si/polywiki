<%@ taglib uri="/tags/c" prefix="c" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<p>
  <a href="${homepage.absoluteUrl}"><c:out value="${homepage.title}" escapeXml="true"/></a>
</p>
<ul>
  <c:forEach items="${pages}" var="page">
    <li><a href="${page.absoluteUrl}"><c:out value="${page.title}" escapeXml="true"/></a></li>
  </c:forEach>
</ul>