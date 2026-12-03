<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<a:countMessage singular="deletedPage.unrestorable.singular" plural="deletedPage.unrestorable.plural"/>
<ul>
<c:forEach items="${objects}" var="page">
  <li><a href="${page.absoluteUrl}">${page.name}</a></li>
</c:forEach>
</ul>
<a:countMessage singular="deletedPage.unrestorable.fix.singular" plural="deletedPage.unrestorable.fix.plural"/>
<ul>
  <a:a href="/private/deletedPage/list.go?wikiId=48" message="deletedPage.backToList" li="true"/>
</ul>
