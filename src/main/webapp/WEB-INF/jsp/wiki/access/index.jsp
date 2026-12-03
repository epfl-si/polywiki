<%@ page import="ch.epfl.kis.polywiki.service.*" %>
<%@ page import="ch.epfl.kis.polywiki.system.*" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<a:flashMessage/>
<c:if test="${empty wikiName}">
  <p><a:message key="wiki.access.input"/></p>
</c:if>
<c:if test="${!empty wikiName}">
  <br/>
</c:if>
<form action="${pageContext.request.contextPath}/private/wiki/access.go">
<table class="wikiAccess">
  <tr><td style="width:3%;padding:0;text-align:right;vertical-align:middle"><label for="wikiName"><%=Constants.SITE_BASE_URL_SECURE%>/</label></td><td><input id="wikiName" type="text" name="wikiName" value="${wikiName}" size="15"/> <input type="submit" value="<a:message key="common.search"/>" id="wikiAccessSubmitButton"/></td></tr>
<c:if test="${isRoot}">
  <tr><td class="formLabel"><label for="username"><a:message key="common.user"/></label></td><td><input id="username" type="text" name="username" value="${username}" size="15" placeholder="<a:message key="user.ldap.principalName.label"/>"/></td></tr>
</c:if>
</table>
</form>
<script type="text/javascript">
  document.access.wikiName.focus();
</script>
<c:if test="${wiki != null}">
  <p><a:message key="wiki.isPublic.${wiki.isPublic}"/></p>

  <p>${userRoleMessage}</p>

  <c:if test="${userRole != 'administrator'}">
    <p>
      <a:message key="wiki.access.ask"/>
    </p>
  </c:if>

  <h3><a:message key="wiki.access.list"/></h3>

  <a:lister>
    <table class="table">
      <thead>
      <tr>
        <a:listerHeader name="principalLabel" label="objectRole.principalLabel.label" width="50%"
                        sortable="false"/>
        <a:listerHeader name="role" label="objectRole.role.label" width="30%" sortable="false"
            />
        <a:listerHeader name="principalName" label="objectRole.principalName.label" width="20%"
                        sortable="false" align="right"/>
      </tr>
      </thead>
      <tbody>
      <c:forEach items="${roles}" var="objectRole">
        <tr>
          <td>
            <%=WebViewService.getLinkedRole(pageContext, "objectRole")%>
          </td>
          <td><a:message key="user.role.${objectRole.role}.label"/></td>
          <td align="right">${objectRole.principalName}</td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </a:lister>

  <c:if test="${userRole == 'administrator'}">
    <ul>
      <a:a href="/private/objectRole/list.go?objectId=${wiki.id}" message="wikiRole.manage" li="true"/>
    </ul>
  </c:if>
  <ul>
    <a:a href="/private/account/groups.go" message="common.account.viewMyGroups" li="true"/>
  </ul>

</c:if>