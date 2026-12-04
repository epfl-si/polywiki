<?xml version="1.0" encoding="ISO-8859-1"?>
<?xml-stylesheet type="text/xsl" href="${pageContext.request.contextPath}/static/rss.xsl"?>
<%@ page import="ch.epfl.kis.polywiki.model.*"%>
<%@ page import="ch.epfl.kis.polywiki.service.*"%>
<%@ page import="ch.epfl.kis.polywiki.util.*"%>
<%@ page import="org.apache.commons.lang3.*"%>
<%@ page import="java.util.*" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<%
  Wiki wiki = (Wiki) request.getAttribute("wiki");
%>
<rss version="2.0">
<channel>
<title><%=WebViewService.getWikiUpdatesRssTitle(wiki, request.getLocale())%></title>
<link>${wiki.absoluteUrl}</link>
<description><%=WebViewService.getWikiUpdatesRssDescription(wiki, request.getLocale())%></description>
<lastBuildDate><%=DateUtil.formatRfc822Date(new Date())%></lastBuildDate>
<ttl>60</ttl>
<c:forEach items="${results}" var="pageArchive">
<%
  PageArchive pageArchive = (PageArchive) pageContext.findAttribute("pageArchive");
%>
<item>
<title><%=WebViewService.getPageArchiveModificationTitle(pageArchive, 2, request.getLocale())%></title>
<link><%=StringEscapeUtils.escapeXml10(UrlService.getViewDiffUrl(pageArchive, UrlService.ABSOLUTE_CONTEXT_PATH))%></link>
<description><%=StringEscapeUtils.escapeXml10(UrlService.getViewDiffUrl(pageArchive, UrlService.ABSOLUTE_CONTEXT_PATH))%></description>
<pubDate><%=DateUtil.formatRfc822Date(pageArchive.getCreated())%></pubDate>
</item>
</c:forEach>
</channel>
</rss>