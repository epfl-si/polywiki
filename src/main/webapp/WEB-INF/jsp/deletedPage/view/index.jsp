<%@ page import="ch.epfl.kis.polywiki.model.*" %>
<%@ page import="ch.epfl.kis.polywiki.system.mvc.controller.*" %>
<%@ page import="ch.epfl.kis.polywiki.system.*" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<div style="font-weight: bold;font-size: 1.1em; background: #cccccc;padding: 1em; margin-bottom: 1em">
<ul>
  <a:a href="/private/deletedPage/restore.go?ids=${a6Object.pageId}&wikiId=${a6Object.wikiId}" message="deletedPage.restoreThis" li="true"/>
  <a:a href="/private/deletedPage/list.go?wikiId=${a6Object.wikiId}" message="deletedPage.backToList" li="true"/>
</ul>
</div>
<%
  Page thePage = (Page) pageContext.findAttribute(Controller.ATTRIBUTE_OBJECT);

  request.setAttribute("hasLatex", thePage.hasLatex());

  out.print(thePage.getContent());
%>
<c:if test="${hasLatex}">
  <script type="text/x-mathjax-config">
    MathJax.Hub.Config({tex2jax: {inlineMath: [['$latex','$']]}});
  </script>
  <script type="text/javascript"
          src="<%=Config.get("latex.script.url")%>">
  </script>
</c:if>