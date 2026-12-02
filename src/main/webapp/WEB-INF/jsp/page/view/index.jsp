<%@ page import="ch.epfl.kis.polywiki.model.*"%>
<%@ page import="ch.epfl.kis.polywiki.system.*" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<%
  Page thePage = (Page) pageContext.findAttribute("viewedObject");

  request.setAttribute("hasLatex", thePage.hasLatex());

  out.print(thePage.getHttpsContent());
%>
<c:if test="${hasLatex}">
  <script type="text/x-mathjax-config">
    MathJax.Hub.Config({tex2jax: {inlineMath: [['$latex','$']]}});
  </script>
  <script type="text/javascript"
          src="<%=Config.get("latex.script.url")%>">
  </script>
</c:if>