<%@ taglib uri="/tags/c" prefix="c" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<c:if test="${isRoot}">
  <form action="${pageContext.request.contextPath}/private/account/groups.go" method="get">
    <a:message key="common.user"/> :
    <input type="text" name="q" value="${q}" size="15" placeholder="<a:message key="user.ldap.principalName.label"/>"/>
    <input type="submit" value="<a:message key="common.search"/>"/>
  </form>
</c:if>
<p>
  <a:message key="common.account.youBelongTo" arg0="${a6Count}" arg1="${loggedUserId}"/>
</p>
<table class="table">
  <thead>
  <tr>
    <th><a:message key="objectRole.principalLabel.label"/></th>
    <th><a:message key="common.description"/></th>
    <th style="text-align:right"><a:message key="objectRole.principalName.label"/></th>
  </tr>
  </thead>
  <c:forEach items="${a6Objects}" var="group">
  <tbody>
  <tr>
    <td>${group.groupname}</td>
    <td>${group.label}</td>
    <td style="text-align:right">${group.name}</td>
  </tr>
  </c:forEach>
  </tbody>
</table>