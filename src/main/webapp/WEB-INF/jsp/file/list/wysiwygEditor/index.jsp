<%@ page import="ch.epfl.kis.polywiki.util.*" %>
<%@ page import="org.apache.commons.lang3.*" %>
<%@ page import="ch.epfl.kis.polywiki.model.file.*" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<script type="text/javascript">
  function setUrl(url)
  {
    window.opener.CKEDITOR.tools.callFunction(1, url);
    window.close();
  }
</script>
<c:if test="${!empty uploaded}">
  <script type="text/javascript">
    setUrl('${uploaded}');
  </script>
</c:if>
<p>
  <a:message key="file.folder"/> : ${linkedPath}
</p>
<a:lister>
  <table class="table">
    <thead>
    <tr>
      <a:listerHeader label="file.name" width="50%" sortable="false"/>
      <a:listerHeader label="file.size" width="15%" sortable="false" align="right"/>
      <a:listerHeader label="file.lastModified" width="25%" sortable="false" align="right"/>
    </tr>
    </thead>
    <tbody>
    <c:forEach items="${results}" var="file">
      <%
        AppFile file = (AppFile) pageContext.findAttribute("file");
        String fileUrl = StringEscapeUtils.escapeEcmaScript(file.getUrl());
        request.setAttribute("fileUrl", fileUrl);
      %>
      <tr>
        <td>
            ${file.icon}
          <c:choose>
            <c:when test="${file.isDirectory == true}">
              <a href="${pageContext.request.contextPath}/private/file/list.go?id=${wiki.id}&amp;path=${file.path}&amp;mode=editor">${file.name}</a>
            </c:when>
            <c:otherwise>
              <a href="#" onclick="javascript:setUrl('${fileUrl}')">${file.name}</a>
            </c:otherwise>
          </c:choose>
        </td>
        <td style="text-align:right"><%=Formatter.fileSize(pageContext)%>
        </td>
        <td style="text-align:right"><%=Formatter.fileDate(pageContext)%>
        </td>
      </tr>
    </c:forEach>
    </tbody>
  </table>
</a:lister>
<br/>
<%@ include file="/WEB-INF/jsp/file/list/edit/newData.jsp" %>