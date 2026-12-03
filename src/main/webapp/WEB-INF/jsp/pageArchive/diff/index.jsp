<%@ taglib uri="/tags/polywiki" prefix="a" %>
${result}
<ul>
  <li><a href="${page.absoluteUrl}"><a:message key="pageArchive.viewCurrentRevision"/></a></li>
  <li><a href="${pageContext.request.contextPath}/private/pageArchive/list.go?id=${page.id}"><a:message key="page.viewHistory"/></a></li>
  <li><a href="${pageContext.request.contextPath}/private/pageArchive/byWiki.go?id=${wiki.id}"><a:message key="wiki.viewHistory"/></a></li>
</ul>