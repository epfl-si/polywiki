<%@ page import="ch.epfl.kis.polywiki.model.*" %>
<%@ page import="ch.epfl.kis.polywiki.service.*" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
  <meta http-equiv="X-UA-Compatible" content="IE=Edge,chrome=1"/>
  <%=WebViewService.getHeadCss(request.getContextPath(), (Wiki) request.getAttribute("wiki"))%>
  <script src="${pageContext.request.contextPath}/static/js/tools.js" type="text/javascript"></script>
  <title><%=WebViewService.getPageTitle(pageContext)%></title>
  <link rel="shortcut icon" href="//www.epfl.ch/favicon.ico" type="image/x-icon" />
${wiki.head}
</head>
<body>

<a href="https://www.epfl.ch"><div id="logo"></div></a>

<div id="title"><c:choose><c:when test="${wiki != null}"><c:out value="${wiki.label}" escapeXml="true"/></c:when><c:otherwise>Wikis</c:otherwise></c:choose></div>

<div id="subtitle"><%=WebViewService.getPageTitle(pageContext)%></div>

<div id="language"><%WebViewService.printLanguageSelection(pageContext);%></div>

<div id="tracking"><%=WebViewService.getNavbar(pageContext)%></div>

<div id="menu"><%WebViewService.printHeaderMenu(pageContext);%></div>