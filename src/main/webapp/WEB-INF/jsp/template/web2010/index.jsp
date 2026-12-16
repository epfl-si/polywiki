<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Transitional//EN"
"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd">
<%@ page import="ch.epfl.kis.polywiki.model.*" %>
<%@ page import="ch.epfl.kis.polywiki.service.*" %>
<%@ page import="ch.epfl.kis.polywiki.system.mvc.controller.*" %>
<%@ page import="ch.epfl.kis.polywiki.util.*" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<%
  Controller.setLocaleAttribute(request);

  String menu = (String) request.getAttribute(Controller.ATTRIBUTE_MENU);

  if (Check.isEmpty(menu))
  {
    request.setAttribute(Controller.ATTRIBUTE_MENU, "./menu/main.jsp");
  }
%>
<html xmlns="http://www.w3.org/1999/xhtml">
  <head>
    <meta http-equiv="X-UA-Compatible" content="IE=Edge,chrome=1"/>
    <title><%=WebViewService.getPageTitle(pageContext)%></title>
    <link rel="shortcut icon" href="//www.epfl.ch/favicon.ico" type="image/x-icon" />
    <%=WebViewService.getHeadCss(request.getContextPath(), (Wiki) request.getAttribute("wiki"))%>
    <script type="text/javascript" src="//www.epfl.ch/js/jquery-epfl.min.js"></script>
    <script type="text/javascript">jQuery.noConflict();</script>
    <script type="text/javascript" src="//www.epfl.ch/js/globalnav.js"></script>
    <script src="${pageContext.request.contextPath}/static/js/tools.js" type="text/javascript"></script>
  </head>
  <body>
    <jsp:include page="include/header.${a6Locale}.jsp"/>

    <div id="main-content">
      <%=WebViewService.getNavbar(pageContext)%>

      <%=WebViewService.getLanguagesSelectionWithUl(pageContext)%>

      <div class="clear"></div>

      <%=WebViewService.getBanner()%>

      <h1><%=WebViewService.getPageTitle(pageContext)%></h1>

      <div id="content" class="content">
        <jsp:include page="${a6Content}"/>
      </div>

      <div class="right-col">
        <jsp:include page="${a6Menu}"/>
      </div>

      <div class="clear"></div>

    </div>

    <div id="footer">
      <%=WebViewService.getFooterWithUl(request)%>
    </div>
    <!-- v-2018-09-06 -->

  </body>

</html>
