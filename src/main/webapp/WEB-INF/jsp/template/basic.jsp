<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN"
"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
<%@ page import="ch.epfl.kis.polywiki.model.*" %>
<%@ page import="ch.epfl.kis.polywiki.service.*" %>
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
  <meta http-equiv="X-UA-Compatible" content="IE=Edge,chrome=1"/>
  <title><%=WebViewService.getPageTitle(pageContext)%></title>
  <link rel="shortcut icon" href="//www.epfl.ch/favicon.ico" type="image/x-icon" />
  <%=WebViewService.getHeadCss(request.getContextPath(), (Wiki) request.getAttribute("wiki"))%>
</head>
<body>
<h1><%=WebViewService.getPageTitle(pageContext)%></h1>
<div id="content" class="content">
  <jsp:include page="${a6Content}"/>
</div>
</body>
</html>