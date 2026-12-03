<%@ page import="ch.epfl.kis.polywiki.util.*"%>
<%@ page import="ch.epfl.kis.polywiki.service.*"%>
<%@ taglib uri="/tags/c" prefix="c" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<h3><a:message key="file.copyTo"/> :</h3>

<p>
  <a:message key="file.folder"/> : ${linkedPath}
</p>

<c:if test="${!empty results}">
  <a:lister>
    <table class="table">
      <tr>
        <a:listerHeader label="file.name" width="55%" sortable="false"/>
        <a:listerHeader label="file.size" width="15%" sortable="false" align="right"/>
        <a:listerHeader label="file.lastModified" width="30%" sortable="false" align="right"/>
      </tr>
      <c:forEach items="${results}" var="file">
        <tr>
          <td>
            ${file.icon} <a href="<%=BaseFileService.getLink(pageContext)%>">${file.name}</a>
          </td>
          <td style="text-align:right"><%=Formatter.fileSize(pageContext)%></td>
          <td style="text-align:right"><%=Formatter.fileDate(pageContext)%></td>
        </tr>
      </c:forEach>
    </table>
  </a:lister>
</c:if>

<form action="${pageContext.request.contextPath}/private/file/copy.go" method="POST">
  <p>
    <input type="submit" name="confirm" value="<a:message key="file.copyHere"/>"/>
    <input type="submit" name="cancel" value="<a:message key="common.cancel"/>"/>
  </p>
  <input type="hidden" name="id" value="${wiki.id}" />
  <input type="hidden" name="path" value="${path}" />
  <c:forEach items="${fp}" var="file">
    <input type="hidden" name="fp" value="${file}" />
  </c:forEach>
</form>