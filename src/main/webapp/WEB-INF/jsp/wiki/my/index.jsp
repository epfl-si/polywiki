<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<a:flashMessage/>
<a:countMessage singular="wiki.list.singular" plural="wiki.list.plural"/>
<a:lister>
  <form name="lister" action="${pageContext.request.contextPath}/private/maskedWiki/insert.go" method="post">
  <table class="table">
    <tr>
      <a:listerSelectAllHeader formName="lister" helpText="common.selectAll"/>
      <a:listerHeader name="title" label="wiki.label.label" width="100%" sortable="false"/>
    </tr>
    <c:forEach items="${a6Objects}" var="wiki">
      <tr>
        <td><input type="checkbox" name="id" value="${wiki.id}"/></td>
        <td><a href="${wiki.absoluteUrl}"><c:out value="${wiki.label}" escapeXml="true"/></a></td>
      </tr>
    </c:forEach>
  </table>
</a:lister>
<p>
  <input type="submit" id="submitMaskWiki" value="<a:message key="common.mask" />"/> ${maskedMessage}
</p>
</form>
<br/>
<form action="${pageContext.request.contextPath}/private/page/search/byUser.go" id="searchByUserForm">
  <a:message key="wiki.my.search"/> : <input type="text" name="q" id="searchByUserQ"> <input type="submit" value=" Go! " id="searchByUserSubmitButton">
</form>