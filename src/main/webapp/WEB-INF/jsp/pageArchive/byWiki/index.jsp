<%@ page import="ch.epfl.kis.polywiki.util.*" %>
<%@ page import="ch.epfl.kis.polywiki.model.*" %>
<%@ page import="ch.epfl.kis.polywiki.service.*" %>
<%@ page import="ch.epfl.kis.polywiki.system.mvc.controller.*" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<a:countMessage singular="pageArchive.byWiki.singular" plural="pageArchive.byWiki.plural"/>
<a:lister>
  <table class="table">
    <tr>
      <a:listerHeader name="created" label="pageArchive.created.label" width="30%" sortable="true"/>
      <a:listerHeader name="title" label="pageArchive.title.label" width="35%" sortable="false"/>
      <a:listerHeader label="common.action" width="35%" sortable="false" align="right"/>
    </tr>
    <c:forEach items="${a6Objects}" var="pageArchive" varStatus="status">
      <%
        PageArchive archive = (PageArchive) pageContext.findAttribute("pageArchive");
        request.setAttribute("diffUrl", UrlService.getViewDiffUrl(archive, UrlService.RELATIVE_CONTEXT_PATH));
        request.setAttribute("diffLabel", WebViewService.getPageArchiveModificationTitle(archive, 1, Controller.getLocale(request)));
      %>
      <tr>
        <td><%=Formatter.formatPageDate(pageContext, "pageArchive")%>
        </td>
        <td><a href="${pageArchive.absoluteUrl}">/${pageArchive.truncatedName}</a></td>
        <td style="text-align:right"><a hreF="${diffUrl}">${diffLabel}</a></td>
      </tr>
    </c:forEach>
  </table>
  <a:listerPages/>
</a:lister>