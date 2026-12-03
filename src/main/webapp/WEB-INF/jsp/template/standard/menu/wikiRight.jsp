<%@ taglib uri="/tags/c" prefix="c" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>

<form action="${pageContext.request.contextPath}/public/search.go">
<div class="boxLevel2Header"><a:message key="common.search" /></div>
<div class="boxLevel2Body">
<input type="text" id="wikiSearchQ" name="q" value="${q}" size="10" /><input type="submit" id="wikiSearchSubmitButton" value=" Go! "/>
</div>
<input type="hidden" name="wikiId" value="${wiki.id}"/>
</form>

<c:if test="${page != null}">
<div class="boxLevel2Header"><a href="#" onclick="showElement('shareBox')"><img src="${pageContext.request.contextPath}/static/images/open.gif" alt="" border="0"></a> <a:message key="common.share"/></div>

<div class="boxLevel2Body" style="display:none" id="shareBox">
&#8226; <a href="#" onclick="showElement('newsletter')"><a:message key="common.emailAlerts"/></a><br/>
<c:if test="${wiki.isPublic}">
&#8226; RSS : <a href="${pageContext.request.contextPath}/public/export/rss/page/updates/${page.id}"><a:message key="page" /></a> / <a href="${pageContext.request.contextPath}/public/export/rss/wiki/updates/${wiki.id}"><a:message key="wiki" /></a><br/>
&#8226; <a href="${pageContext.request.contextPath}/public/export/html/page/${page.id}"><a:message key="common.htmlExport"/></a><br/>
</c:if>
&#8226; <a href="${pageContext.request.contextPath}/public/subscription/submit.go?wikiId=${wiki.id}&amp;pageId=${page.id}"><a:message key="common.emailAlerts"/></a>
</div>

</c:if>