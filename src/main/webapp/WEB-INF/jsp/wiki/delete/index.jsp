<%@ taglib uri="/tags/c" prefix="c" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<form action="${pageContext.request.contextPath}/private/wiki/delete.go" method="post">
  <input type="hidden" name="id" value="${wiki.id}"/>
  <a:token/>
  <p>
    <a:message key="wiki.delete.ask.singular"/>
  </p>
  <p>
    <strong>${wiki.label}</strong>
  </p>
  <p>
    <input type="submit" name="actionConfirm" value="<a:message key="common.yes" />"/>
    <input type="submit" name="actionCancel" value="<a:message key="common.no" />"/>
  </p>
</form>