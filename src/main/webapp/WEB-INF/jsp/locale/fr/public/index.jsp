<%@ page import="ch.epfl.kis.polywiki.service.*,
                 ch.epfl.kis.polywiki.system.*"%>
<%@ page import="java.util.*" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<img src="/static/images/splash-fr.jpg" alt=""/>

<p>
  Les wikis sont un moyen simple et rapide de cr&eacute;er et de g&eacute;rer des sites web.
</p>
<p>
  Ils favorisent le travail collaboratif en offrant un suivi des versions pouss&eacute; et en permettant &agrave;
  plusieurs personnes de travailler facilement sur un document donn&eacute;.
</p>

<h3>Cr&eacute;ation d'un nouveau wiki</h3>

<p>
  Wiki.epfl.ch h&eacute;berge les diff&eacute;rents wikis de l'EPFL. Si vous &ecirc;tes un membre
  de l'&eacute;cole (&eacute;tudiant ou membre du personnel), vous pouvez <a:a href="/private/wiki/insert.go">cr&eacute;er votre propre wiki</a:a>,
  cela ne prend qu'une minute.
</p>

<h3>Derni&egrave;res pages modifi&eacute;es</h3>
<%
  Collection lastPages = Factory.get(PageService.class).lastPublic();
  request.setAttribute("lastPages", lastPages);
%>
<ul>
<c:forEach items="${lastPages}" var="page">
  <li><a href="${page.absoluteUrl}"><c:out value="${page.title}" escapeXml="true"/></a></li>
</c:forEach>
</ul>

<jsp:include page="/WEB-INF/jsp/content/search/box.jsp" />