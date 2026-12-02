<%@ page import="ch.epfl.kis.polywiki.security.*" %>
<div class="boxLevel2Header">
<a href="#" onclick="showElement('thisWikiBox')"><img src="${pageContext.request.contextPath}/static/images/open.gif" alt="" border="0"></a> <a:message key="wiki.this" />
</div>
<div class="boxLevel2Body" id="thisWikiBox"<%if (request.getSession().getAttribute(ch.epfl.kis.polywiki.security.ServletSecurityContext.SESSION_ATTRIBUTE_USER) == null)
  out.print(" style=\"display:none\"");%>>
&#8226; <a href="${pageContext.request.contextPath}/private/file/list.go?id=${wiki.id}"><a:message key="file.plural"/></a><br/>
&#8226; <a href="${pageContext.request.contextPath}/private/page/insert.go?wikiId=${wiki.id}"><a:message key="page.insert.short" /></a><br/>
&#8226; <a href="${pageContext.request.contextPath}/private/wiki/manage.go?id=${wiki.id}"><a:message key="common.administration"/></a><br/>
</div>