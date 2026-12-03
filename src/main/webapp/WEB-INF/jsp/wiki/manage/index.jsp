<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<a:flashMessage/>
<%-- TEMP remove this after migration --%>
<c:if test="${wiki.templateId == 1}">
<div style="background:#c6e8ae;padding:5px;font-size:12pt;border-top:1px dotted green;border-bottom:1px dotted green"><a:message key="temp.newTemplates"/></div>
</c:if>
<ul>
<c:choose>
  <c:when test="${empty role || role == 'reader'}">
  <li><a href="${wiki.absoluteUrl}"><a:message key="wiki.consult" /></a></li>
  </c:when>
  <c:otherwise>
  <li><a href="${wiki.absoluteUrl}"><a:message key="wiki.consultEdit" /></a></li>
  </c:otherwise>
</c:choose>
  <a:a href="/private/pageArchive/byWiki.go?id=${wiki.id}" message="wiki.viewLastModifications" li="true"/>
  <c:if test="${role == 'editor' || role == 'administrator'}">
    <a:a href="/private/deletedPage/list.go?wikiId=${wiki.id}" message="wiki.viewDeletedPages" li="true"/>
  </c:if>
</ul>
<c:choose>
  <c:when test="${role == 'administrator'}">
  <ul>
    <a:a href="/private/wiki/update.go?id=${wiki.id}" message="wiki.update" li="true"/>
    <a:a href="/private/objectRole/list.go?objectId=${wiki.id}" message="wikiRole.manage" li="true"/>
  </ul>
  <ul>
    <a:a href="/private/wiki/advanced.go?id=${wiki.id}" message="wiki.advancedOptions" li="true"/>
  </ul>
  <ul>
    <a:a href="/private/wiki/delete.go?id=${wiki.id}" message="wiki.delete" li="true"/>
  </ul>
  </c:when>
</c:choose>