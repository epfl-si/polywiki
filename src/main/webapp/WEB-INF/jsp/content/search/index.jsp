<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<jsp:include page="/WEB-INF/jsp/content/search/box.jsp" />
<a:countMessage singular="search.list.singular" plural="search.list.plural" />
<a:lister>
  <c:forEach items="${a6Objects}" var="result">
    <strong>
      <c:choose>
        <c:when test="${empty result.mimeType or result.mimeType == 'text/html'}"></c:when>
        <c:when test="${result.mimeType == 'text/plain'}">[TEXT]</c:when>
        <c:when test="${result.mimeType == 'application/rtf'}">[RTF]</c:when>
        <c:when test="${result.mimeType == 'application/pdf'}">[PDF]</c:when>
        <c:when test="${result.mimeType == 'application/postscript'}">[PS]</c:when>
        <c:when test="${result.mimeType == 'application/vnd.ms-powerpoint'}">[MS POWERPOINT]</c:when>
        <c:when test="${result.mimeType == 'application/vnd.ms-excel'}">[MS EXCEL]</c:when>
        <c:when test="${result.mimeType == 'application/msword'}">[MS WORD]</c:when>
        <c:otherwise>[${result.mimeType}]</c:otherwise>
      </c:choose>
      <a href="${result.url}">${result.title}</a></strong>
    <br/>
    ${result.summary}<br/>
    <span style="color:#008000">${result.url}</span><br/><br/>
  </c:forEach>
  <a:listerPages />
</a:lister>