<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<a:flashMessage/>
<form action="${pageContext.request.contextPath}/private/account/groups.go" method="get">
  <a:message key="common.user"/> :
  <input type="text" name="q" value="${q}" placeholder="<a:message key="user.ldap.principalName.label"/>"/>
  <input type="submit" value="<a:message key="common.search"/>"/>
</form>