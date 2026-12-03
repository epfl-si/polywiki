<%@ page import="ch.epfl.kis.polywiki.util.*" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<form action="${pageContext.request.contextPath}/private/pageArchive/revert.go" method="post">
  <a:token />
  <input type="hidden" name="id" value="${archive.id}">
  <p>
    <a:message key="pageArchive.revert.ask"/>
  </p>
  <ul>
    <li><%=Formatter.formatPageDate(pageContext, "archive")%> (${archive.userLabel})</li>
  </ul>
  <p>
    <input type="submit" name="actionConfirm" value="<a:message key="common.yes" />" />
    <input type="submit" name="actionCancel" value="<a:message key="common.no" />" />
  </p>
</form>