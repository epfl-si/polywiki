<%@ page import="ch.epfl.kis.polywiki.system.mvc.controller.*" %>
<%
  Controller.setLocaleAttribute(request);
%>
<%@ include file="/WEB-INF/jsp/template/standard/include/header.jsp" %>

<div id="main">

<table width="100%">

<tr valign="top">

<td id="column1">
<jsp:include page="/WEB-INF/jsp/template/standard/menu/wikiLeft.jsp" />
</td>

<td width="3"></td>

<td id="column2">
<jsp:include page="${a6Content}"/>
</td>

<td width="3"></td>

<td id="column3">
  <jsp:include page="/WEB-INF/jsp/template/standard/menu/wikiRight.jsp" />
</td>

</tr>

</table>

<jsp:include page="/WEB-INF/jsp/template/standard/include/footer.jsp"/>

</div>

<script type="text/javascript">

  var _gaq = _gaq || [];
  _gaq.push(['_setAccount', 'UA-4833294-1']);
  _gaq.push(['_setDomainName', '.epfl.ch']);
  _gaq.push(['_trackPageview']);

  (function() {
    var ga = document.createElement('script'); ga.type = 'text/javascript'; ga.async = true;
    ga.src = ('https:' == document.location.protocol ? 'https://ssl' : 'http://www') + '.google-analytics.com/ga.js';
    var s = document.getElementsByTagName('script')[0]; s.parentNode.insertBefore(ga, s);
  })();

</script>

</body>
</html>