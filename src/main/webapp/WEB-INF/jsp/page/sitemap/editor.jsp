<%@ taglib uri="/tags/c" prefix="c" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<script type="text/javascript">
  function setUrl(url)
  {
    window.opener.CKEDITOR.tools.callFunction(1, url);
    window.close();
  }
</script>
<h3><a:message key="page.youWantToMakeLinkTo"/> :</h3>
<ul style="margin-top: 1em">
  <li>
    <a href="${pageContext.request.contextPath}/private/file/list.go?id=${wiki.id}&mode=editor"><a:message
        key="file.aFile"/></a>
  </li>
  <li style="margin-top: 1em"><a:message key="page.a"/> :
    <ul>
      <li><a href="#" onclick="javascript:setUrl('${homepage.absoluteUrl}')"><c:out value="${homepage.title}"
                                                                                    escapeXml="true"/></a></li>
      <c:forEach items="${pages}" var="page">
      <li>
        <a href="#" onclick="javascript:setUrl('${page.absoluteUrl}')"><c:out value="${page.title}"
                                                                              escapeXml="true"/></a>
      </li>
      </c:forEach>
  </li>
</ul>