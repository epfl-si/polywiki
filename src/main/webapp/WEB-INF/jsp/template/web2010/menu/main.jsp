<%@ page import="ch.epfl.kis.polywiki.service.*" %>
<%@ page import="ch.epfl.kis.polywiki.system.mvc.controller.*" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<%
  Controller.setLocaleAttribute(request);
%>
<c:if test="${wiki != null && wiki.id != 0}">
  <form id="app-search" action="/public/search.go">
    <input type="hidden" name="wikiId" value="${wiki.id}"/>
    <input id="wikiSearchQ" type="text" name="q" value="${q}" class="search-input" placeholder="<a:message key="wiki.search.this"/>"/>
    <button id="wikiSearchSubmitButton" title="<a:message key="common.search"/>" class="search-button local-color" type="submit"><a:message key="wiki.search.this"/></button>
  </form>
</c:if>
<ul class="tree">
  <c:if test="${wiki != null && wiki.id != 0}">
    <li class="inpath"><a:message key="wiki.this"/>
      <ul>
        <li><a href="${wiki.absoluteUrl}"><a:message key="common.home"/></a></li>
        <li><a href="${wiki.sitemapUrl}"><a:message key="common.sitemap"/></a></li>
        <li><a href="${pageContext.request.contextPath}/private/file/list.go?id=${wiki.id}"><a:message
            key="file.plural"/></a></li>
        <li><a id="linkNewPage" href="${pageContext.request.contextPath}/private/page/insert.go?wikiId=${wiki.id}"><a:message
            key="page.insert.short"/></a></li>
        <li><a href="${pageContext.request.contextPath}/private/wiki/manage.go?id=${wiki.id}"><a:message
            key="common.administration"/></a></li>
      </ul>
    </li>
  </c:if>
  <li class="inpath">
    <a:message key="common.mainMenu"/>
    <ul>
      <li><a href="<%=UrlService.getUrl("/", UrlService.ABSOLUTE_CONTEXT_PATH)%>"><a:message key="common.home"/></a>
      </li>
      <li><a href="<%=UrlService.getUrl("/private/wiki/my.go", UrlService.ABSOLUTE_CONTEXT_PATH)%>"><a:message
          key="wiki.my"/></a></li>
      <li><a href="<%=UrlService.getUrl("/private/wiki/insert.go", UrlService.ABSOLUTE_CONTEXT_PATH)%>"><a:message
          key="wiki.insert.short"/></a></li>
      <li><a href="https://wiki.epfl.ch/help-${a6Locale}"><a:message key="common.help"/></a></li>
    </ul>
  </li>
</ul>