<%@ page import="ch.epfl.kis.polywiki.service.*,
                 ch.epfl.kis.polywiki.system.*"%>
<%@ page import="java.util.*" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<img src="/static/images/splash-en.jpg" alt=""/>

<p>
  Wikis are a simple and effective way to create and manage websites.
</p>
<p>
  They make collaborative work easier by allowing several people to work on the same document.
</p>

<h3>Creating a new wiki</h3>

<p>
  Wiki.epfl.ch hosts the EPFL wikis. If you are a school member (student or staff),
  you can <a:a href="/private/wiki/insert.go">create your own wiki</a:a>, it only takes a minute.
</p>

<h3>Last modified pages</h3>
<%
  Collection lastPages = Factory.get(PageService.class).lastPublic();
  request.setAttribute("lastPages", lastPages);
%>
<ul>
<c:forEach items="${lastPages}" var="page">
  <li><a href="${page.absoluteUrl}"><c:out value="${page.title}" escapeXml="true"/></a></li>
</c:forEach>
</ul>

<jsp:include page="/WEB-INF/jsp/content/search/box.jsp" />