<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<p>
  <a:message key="common.security.notEnoughRights"/>
</p>
<ul>
  <li><a href="${pageContext.request.contextPath}/private/wiki/access.go?wikiName=${wiki.name}"><a:message key="wiki.access.view"/></a></li>
</ul>
<c:if test="${wiki.isPublic}">
  <ul>
    <c:if test="${page.id != 0}">
      <li><a href="${page.absoluteUrl}"><a:message key="page.backToPage"/></a></li>
    </c:if>
    <li><a href="${wiki.absoluteUrl}"><a:message key="wiki.backToWiki"/></a></li>
  </ul>
</c:if>