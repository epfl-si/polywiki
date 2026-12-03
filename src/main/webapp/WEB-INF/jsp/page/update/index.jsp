<%@ page import="ch.epfl.kis.polywiki.form.*" %>
<%@ page import="ch.epfl.kis.polywiki.form.*" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<a:flashMessage/>
<%
  new PageForm(pageContext, Form.MODE_UPDATE).print();;
%>
<%@ include file="/WEB-INF/jsp/common/editor.jsp" %>
<jsp:include page="/WEB-INF/jsp/common/script.jsp" />