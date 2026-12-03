<%@ taglib uri="/tags/polywiki" prefix="a" %>
<a:flashMessage/>
<p>
  <a:message key="comment.list.empty"/>
</p>
<ul>
  <li><a href="${pageContext.request.contextPath}/private/comment/insert.go?pageId=${page.id}"><a:message key="comment.insert.new"/></a></li>
  <li><a href="${page.absoluteUrl}"><a:message key="page.backToPage" /></a></li>
</ul>
