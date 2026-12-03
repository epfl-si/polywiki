<%@ page import="ch.epfl.kis.polywiki.util.*" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<p>
  <a:message key="file.folder"/> : ${linkedPath}
</p>

<form action="${pageContext.request.contextPath}/private/file/rename.go" method="post">
  <input type="hidden" name="id" value="${wiki.id}"/>
  <input type="hidden" name="path" value="${path}"/>
  <a:lister>
    <table class="table">
      <tr>
        <a:listerHeader label="file.name" width="50%" sortable="false"/>
        <a:listerHeader label="file.size" width="10%" sortable="false" align="right"/>
        <a:listerHeader label="file.lastModified" width="30%" sortable="false" align="right"/>
      </tr>
      <c:forEach items="${results}" var="file">
        <tr>
          <td>
              ${file.icon}
            <input type="hidden" name="fp" value="${file.path}"/>
            <input type="text" size="20" name="new${file.pathHashCode}" value="${file.name}"/><br/>
          </td>
          <td style="text-align:right"><%=Formatter.fileSize(pageContext)%>
          </td>
          <td style="text-align:right"><%=Formatter.fileDate(pageContext)%>
          </td>
        </tr>
      </c:forEach>
    </table>
  </a:lister>
  <input type="submit" name="confirm" value="<a:message key="file.rename"/>"/>
  <input type="submit" name="cancel" value="<a:message key="common.cancel"/>"/>
</form>