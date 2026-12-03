<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<script type="text/javascript" src="${pageContext.request.contextPath}/public/tools.js"></script>
<%@ include file="../common/search.jsp" %>
<a:countMessage singular="wiki.directory.search.singular" plural="wiki.directory.search.plural"/>
<a:lister>
  <table class="table">
    <tr>
      <a:listerHeader name="label" label="wiki.label.label" width="30%"/>
      <a:listerHeader name="description" label="wiki.description.label" width="70%" sortable="false"/>
    </tr>
    <c:forEach items="${a6Objects}" var="wiki">
      <tr valign="top">
        <td><a href="${wiki.absoluteUrl}"><c:out value="${wiki.label}" escapeXml="true"/></a></td>
        <td>${wiki.description}</td>
      </tr>
    </c:forEach>
  </table>
  <a:listerPages/>
</a:lister>