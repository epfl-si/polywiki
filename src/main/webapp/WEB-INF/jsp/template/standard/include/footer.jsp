<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<div id="footer">
<c:if test="${wiki != null}"><a href="${wiki.sitemapUrl}"><a:message key="common.sitemap"/></a> &middot; </c:if>
<c:choose>
  <c:when test="${!empty wiki.footer}">${wiki.footer}</c:when>
  <c:otherwise><a:message key="common.footer"/></c:otherwise>
</c:choose>
</div>
<!-- v-2018-09-06 -->