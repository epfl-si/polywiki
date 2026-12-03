<%@ page import="ch.epfl.kis.polywiki.util.*" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<a:flashMessage/>
<p>
  <a:message key="file.folder"/> : ${linkedPath}
</p>

<form name="file" action="${pageContext.request.contextPath}/private/file/dispatcher.go">
  <a:lister>
    <table class="table">
      <thead>
      <tr>
        <a:listerSelectAllHeader formName="file" width="1%" helpText="common.selectAll"/>
        <a:listerHeader label="file.name" width="55%" sortable="false"/>
        <a:listerHeader label="file.size" width="15%" sortable="false" align="right"/>
        <a:listerHeader label="file.lastModified" width="30%" sortable="false" align="right"/>
      </tr>
      </thead>
      <tbody>
      <c:forEach items="${results}" var="file">
        <tr>
          <td><input type="checkbox" name="fp" value="${file.path}"/></td>
          <td>
            ${file.fileManagerLink}
          </td>
          <td style="text-align:right"><%=Formatter.fileSize(pageContext)%></td>
          <td style="text-align:right"><%=Formatter.fileDate(pageContext)%></td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
  </a:lister>

  <p>
    <a:message key="file.selection"/> :
    <input type="submit" name="delete" id="buttonDelete"
           value="<a:message key="file.delete"/>"
           onclick="return confirm('<a:message key="file.delete.askConfirmation"/>')">
    <input type="submit" name="kopy" id="buttonCopy" value="<a:message key="file.copy"/>"/>
    <input type="submit" name="move" id="buttonMove"
           value="<a:message key="file.move"/>"/>
    <input type="submit" name="rename" id="buttonRename"
           value="<a:message key="file.rename"/>"/>
  </p>
  <input type="hidden" name="id" value="${wiki.id}"/>
  <input type="hidden" name="path" value="${path}"/>
</form>
<br/>
<%@ include file="/WEB-INF/jsp/file/list/edit/newData.jsp" %>