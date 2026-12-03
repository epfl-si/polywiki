<%@ page import="ch.epfl.kis.polywiki.security.*" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%
  String thisPageLiCss = "";

  if (request.getSession().getAttribute(ServletSecurityContext.SESSION_ATTRIBUTE_USER) != null)
  {
    thisPageLiCss = " class=\"inpath\"";
  }

  request.setAttribute("thisPageLiCss", thisPageLiCss);
%>
<form id="app-search" action="/public/search.go">
  <input type="hidden" name="wikiId" value="${wiki.id}"/>
  <input id="wikiSearchQ" type="text" name="q" value="${q}" class="search-input" placeholder="<a:message key="wiki.search.this"/>"/>
  <button id="wikiSearchSubmitButton" title="<a:message key="common.search"/>" class="search-button local-color" type="submit"><a:message key="wiki.search.this"/></button>
</form>
<ul class="tree">
  <li class="inpath"><a:message key="wiki.this"/>
    <ul>
      <li><a href="${wiki.absoluteUrl}"><a:message key="common.home"/></a></li>
      <li><a href="${wiki.sitemapUrl}"><a:message key="common.sitemap"/></a></li>
      <li><a href="${pageContext.request.contextPath}/private/file/list.go?id=${wiki.id}"><a:message
          key="file.plural"/></a> </li>
      <li><a id="linkNewPage" href="${pageContext.request.contextPath}/private/page/insert.go?wikiId=${wiki.id}"><a:message
          key="page.insert.short"/></a></li>
      <li><a id="linkAdministration" href="${pageContext.request.contextPath}/private/wiki/manage.go?id=${wiki.id}"><a:message
          key="common.administration"/></a></li>
    </ul>
  </li>
  <c:if test="${page != null && page.id != 0}">
    <li${thisPageLiCss}><a:message key="page.this"/>
      <ul>
        <li><a id="linkPageUpdate" href="${pageContext.request.contextPath}/private/page/update.go?id=${page.id}"><a:message
            key="common.update"/></a></li>
        <li><a href="${pageContext.request.contextPath}/private/page/clean.go?id=${page.id}"><a:message
            key="common.clean"/></a>  </li>
        <li><a id="linkPageDelete" href="${pageContext.request.contextPath}/private/page/delete.go?id=${page.id}"><a:message
            key="common.delete"/></a></li>
        <li><a id="linkPageArchiveList" href="${pageContext.request.contextPath}/private/pageArchive/list.go?id=${page.id}"><a:message
            key="common.history"/></a></li>
        <li><a id="linkPagePrint" href="${pageContext.request.contextPath}/public/page/print.go?id=${page.id}"><a:message
            key="common.print"/></a></li>
          <%-- if the page has no comment we add rel="nofollow" so it's not indexed by search engines--%>
        <c:choose>
          <c:when test="${page.numComment == 0}">
            <li><a id="linkPageComments" href="${pageContext.request.contextPath}/public/comment/list.go?pageId=${page.id}"
                   rel="nofollow"><a:message key="comment.plural"/> (${page.numComment})</a></li>
          </c:when>
          <c:otherwise>
            <li><a id="linkPageComments" href="${pageContext.request.contextPath}/public/comment/list.go?pageId=${page.id}"><a:message
                key="comment.plural"/> (${page.numComment})</a></li>
          </c:otherwise>
        </c:choose>
      </ul>
    </li>
    <li id="liShare"><a:message key="common.share"/>
      <ul>
        <c:if test="${wiki.isPublic}">
          <li><a href="${pageContext.request.contextPath}/public/export/rss/page/updates/${page.id}"><a:message
              key="common.rss.page"/></a></li>
          <li><a
              href="${pageContext.request.contextPath}/public/export/rss/wiki/updates/${wiki.id}"><a:message
              key="common.rss.wiki"/></a></li>
          <li><a id="linkHtmlExport" href="${pageContext.request.contextPath}/public/export/html/page/${page.id}"><a:message
              key="common.htmlExport"/></a></li>
        </c:if>
        <li><a href="${pageContext.request.contextPath}/public/subscription/submit.go?wikiId=${wiki.id}&amp;pageId=${page.id}"><a:message key="common.emailAlerts"/></a></li>
      </ul>
    </li>
  </c:if>
</ul>