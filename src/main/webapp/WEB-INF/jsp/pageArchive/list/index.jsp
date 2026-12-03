<%@ page import="ch.epfl.kis.polywiki.util.*" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<script type="text/javascript">
  function check()
  {
    var count = 0;
    var total = document.diff.ids.length;
    for (i = 0; i < total; i++)
    {
      if (eval("document.diff.ids[" + i + "].checked") == true)
      {
        count += 1;
      }
    }

    if (count != 2)
    {
      alert('<a:message key="pageArchive.diff.mustSelect2"/>');
      return false;
    }
  }
</script>
<a:flashMessage/>
<a:countMessage singular="pageArchive.list.singular" plural="pageArchive.list.plural"/>
<form action="${pageContext.request.contextPath}/private/pageArchive/diff.go" name="diff">
  <a:lister>
    <table class="table">
      <tr>
        <a:listerHeader name="ids" label="" width="1%"/>
        <a:listerHeader name="created" label="pageArchive.created.label" width="25%" sortable="true"/>
        <a:listerHeader name="userLabel" label="pageArchive.userLabel.label" width="25%" sortable="true"/>
        <a:listerHeader name="action" label="pageArchive.action.label" sortable="false" width="25%"/>
        <a:listerHeader name="view" label="pageArchive.revision" align="right" sortable="false" width="25%"/>
      </tr>
      <c:forEach items="${a6Objects}" var="pageArchive" varStatus="status">
        <tr>
          <td><input type="checkbox" name="ids" value="${pageArchive.id}" id="checkboxPageArchive${status.index}"/></td>
          <td><%=Formatter.formatPageDate(pageContext, "pageArchive")%>
          </td>
          <td>${pageArchive.userLabel}</td>
          <td><a:message key="pageArchive.action.label.${pageArchive.action}"/></td>
          <td align="right">
            <c:choose>
              <c:when test="${status.first && (param.page == null || param.page == '1')}">
                <a href="${page.absoluteUrl}"><a:message key="pageArchive.viewRevision"/></a>
              </c:when>
              <c:otherwise>
                <a id="viewPageArchive${status.index}" href="${pageContext.request.contextPath}/private/pageArchive/view.go?id=${pageArchive.id}"><a:message
                    key="pageArchive.viewRevision"/></a> | <a
                  href="${pageContext.request.contextPath}/private/pageArchive/revert.go?id=${pageArchive.id}"><a:message
                  key="pageArchive.revertRevision"/></a>
              </c:otherwise>
            </c:choose>
          </td>
        </tr>
      </c:forEach>
    </table>
    <a:listerPages/>
  </a:lister>
  <c:if test="${a6Count > 1}">
    <input type="hidden" name="id" value="${page.id}"/>
    <input type="submit" value="<a:message key="pageArchive.viewDiff"/>" onclick="return check()" id="compareSubmitButton"/>
  </c:if>
</form>
<br/>
<ul>
  <li><a href="${page.absoluteUrl}"><a:message key="pageArchive.viewCurrentRevision"/></a></li>
</ul>