<%@ page import="ch.epfl.kis.polywiki.service.*" %>
<%@ page import="ch.epfl.kis.polywiki.system.mvc.controller.*" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<%
  Controller.setLocaleAttribute(request);
%>
<c:if test="${wiki != null && wiki.id != 0}">
<%@ include file="/WEB-INF/jsp/template/standard/menu/wikiNavigation.jsp"%>
<%@ include file="/WEB-INF/jsp/template/standard/menu/thisWiki.jsp"%>
</c:if>

<div class="boxLevel1Header">
<a:message key="common.mainMenu" />
</div>

<div class="boxLevel1Body">
&#8226; <a href="<%=UrlService.getUrl("/", UrlService.ABSOLUTE_CONTEXT_PATH)%>"><a:message key="common.home" /></a><br/>
&#8226; <a href="<%=UrlService.getUrl("/private/wiki/my.go", UrlService.ABSOLUTE_CONTEXT_PATH)%>"><a:message key="wiki.my" /></a><br/>
&#8226; <a href="<%=UrlService.getUrl("/private/wiki/insert.go", UrlService.ABSOLUTE_CONTEXT_PATH)%>"><a:message key="wiki.insert.short" /></a><br/>
&#8226; <a href="https://wiki.epfl.ch/help-${a6Locale}"><a:message key="common.help" /></a>
</div>