<%@ page import="ch.epfl.kis.polywiki.security.*"%>
<%@ taglib uri="/tags/c" prefix="c" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>

<%@ include file="/WEB-INF/jsp/template/standard/menu/wikiNavigation.jsp"%>

<%@ include file="/WEB-INF/jsp/template/standard/menu/thisWiki.jsp"%>

<c:if test="${page != null && page.id != 0}"> 
<div class="boxLevel2Header">
<a href="#" onclick="showElement('thisPageBox')"><img src="${pageContext.request.contextPath}/static/images/open.gif" alt="" border="0"></a> <a:message key="page.this" />
</div>
<div class="boxLevel2Body" id="thisPageBox"<%if(request.getSession().getAttribute(ServletSecurityContext.SESSION_ATTRIBUTE_USER)==null)out.print(" style=\"display:none\"");%>>
&#8226; <a id="linkPageUpdate" href="${pageContext.request.contextPath}/private/page/update.go?id=${page.id}"><a:message key="common.update"/></a><br/>
&#8226; <a id="linkPageClean" href="${pageContext.request.contextPath}/private/page/clean.go?id=${page.id}"><a:message key="common.clean"/></a><br/>
&#8226; <a id="linkPageDelete" href="${pageContext.request.contextPath}/private/page/delete.go?id=${page.id}"><a:message key="common.delete"/></a><br/>
&#8226; <a href="${pageContext.request.contextPath}/private/pageArchive/list.go?id=${page.id}"><a:message key="common.history"/></a><br/>
<%-- if the page has no comment we add rel="nofollow" so it's not indexed by search engines--%>
<c:choose>
  <c:when test="${page.numComment == 0}">
&#8226; <a id="linkPageComments" href="${pageContext.request.contextPath}/public/comment/list.go?pageId=${page.id}" rel="nofollow"><a:message key="comment.plural" /> (${page.numComment})</a><br/>
  </c:when>
  <c:otherwise>
&#8226; <a id="linkPageComments" href="${pageContext.request.contextPath}/public/comment/list.go?pageId=${page.id}"><a:message key="comment.plural" /> (${page.numComment})</a><br/>
  </c:otherwise>
</c:choose>
</div>

</c:if>