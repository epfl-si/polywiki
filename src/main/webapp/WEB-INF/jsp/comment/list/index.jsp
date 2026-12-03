<%@ page import="ch.epfl.kis.polywiki.model.*"%>
<%@ page import="ch.epfl.kis.polywiki.service.*"%>
<%@ page import="ch.epfl.kis.polywiki.system.Config" %>
<%@ page import="jakarta.servlet.jsp.jstl.core.*" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<a:flashMessage/>
<a:countMessage singular="comment.list.singular" plural="comment.list.plural"/>
<c:forEach items="${a6Objects}" var="comment" varStatus="status">
<%
  Comment comment = (Comment) pageContext.findAttribute("comment");

  if (comment.hasLatex())
  {
    request.setAttribute("hasLatex", true);
  }

  LoopTagStatus status = (LoopTagStatus) pageContext.findAttribute("status");

  WebViewService.printComment(comment, pageContext, status.getIndex());
%>
</c:forEach>
<br/>
<ul>
  <li><a href="${pageContext.request.contextPath}/private/comment/insert.go?pageId=${page.id}"><a:message key="comment.insert.new"/></a></li>
  <li><a href="${page.absoluteUrl}"><a:message key="page.backToPage" /></a></li>
</ul>
<c:if test="${hasLatex}">
  <script type="text/x-mathjax-config">
    MathJax.Hub.Config({tex2jax: {inlineMath: [['$latex','$']]}});
  </script>
  <script type="text/javascript"
          src="<%=Config.get("latex.script.url")%>">
  </script>
</c:if>