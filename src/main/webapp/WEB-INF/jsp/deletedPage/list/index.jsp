<%@ page import="ch.epfl.kis.polywiki.util.*" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<a:flashMessage/>
<a:countMessage singular="deletedPage.list.singular" plural="deletedPage.list.plural"/>
<form action="${pageContext.request.contextPath}/private/deletedPage/restore.go" method="post" name="restore">
  <a:lister>
    <table class="table">
      <thead>
      <tr>
        <a:listerSelectAllHeader formName="restore" width="1%"/>
        <a:listerHeader name="name" label="page.name.label" width="40%" sortable="true"/>
        <a:listerHeader name="userLabel" label="page.userLabel.label" width="30%" sortable="true"/>
        <a:listerHeader name="created" label="page.created.label" width="30%" sortable="true" align="right"/>
      </tr>
      </thead>
      <a:listerPages/>
      <c:forEach items="${a6Objects}" var="page">
        <tr>
          <td><input type="checkbox" name="ids" value="${page.pageId}"/></td>
          <td><a
              href="${pageContext.request.contextPath}/private/deletedPage/view.go?id=${page.id}">/${page.truncatedName}</a>
          </td>
          <td>${page.userLabel}</td>
          <td align="right"><%=Formatter.formatPageDate(pageContext, "page")%>
          </td>
        </tr>
      </c:forEach>
    </table>
  </a:lister>
  <input type="hidden" name="wikiId" value="${wiki.id}"/>
  <input type="submit" id="deletedPageRestoreSubmitButton" value="<a:message key="page.restore"/>"/>
</form>