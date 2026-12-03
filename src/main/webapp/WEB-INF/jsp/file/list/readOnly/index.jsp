<%@ page import="ch.epfl.kis.polywiki.util.*" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<p>
  <a:message key="file.folder"/> : ${linkedPath}
</p>
<a:lister>
  <table class="table">
    <tr>
      <a:listerHeader label="file.name" width="50%" sortable="false"/>
      <a:listerHeader label="file.size" width="15%" sortable="false" align="right"/>
      <a:listerHeader label="file.lastModified" width="25%" sortable="false" align="right"/>
    </tr>
    <c:forEach items="${results}" var="file">
      <tr>
        <td>
          <c:choose>
            <c:when test="${file.isDirectory == true}">
              ${file.icon} <a href="${pageContext.request.contextPath}/private/file/list.go?id=${wiki.id}&path=${file.path}">${file.name}</a>
            </c:when>
            <c:otherwise>
              ${file.icon} <a href="${file.url}" target="_blank">${file.name}</a>
            </c:otherwise>
          </c:choose>
        </td>
        <td style="text-align:right"><%=Formatter.fileSize(pageContext)%></td>
        <td style="text-align:right"><%=Formatter.fileDate(pageContext)%></td>
      </tr>
    </c:forEach>
  </table>
</a:lister>