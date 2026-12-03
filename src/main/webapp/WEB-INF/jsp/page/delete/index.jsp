<%@ page import="ch.epfl.kis.polywiki.system.mvc.controller.*" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<p>
  <a:message key="page.delete.ask.singular"/>
</p>
<form action="${pageContext.request.contextPath}/private/page/delete.go" method="post">
  <a:token />
  <input type="hidden" name="wikiId" value="${wiki.id}" />
  <input type="hidden" name="id" value="${a6Object.id}">
  <strong><c:out value="${a6Object.title}" escapeXml="true"/></strong>
<p>
  <input type="submit" name="<%=Controller.PARAMETER_ACTION_CONFIRM%>" value="<a:message key="common.yes" />" /> <input type="submit" name="<%=Controller.PARAMETER_ACTION_CANCEL%>" value="<a:message key="common.no" />" />
</p>
</form>