<%@ page import="ch.epfl.kis.polywiki.form.*" %>
<%@ page import="ch.epfl.kis.polywiki.form.*" %>
<%
  new PageForm(pageContext, Form.MODE_INSERT).print();;
%>
<%@ include file="/WEB-INF/jsp/common/editor.jsp" %>
<jsp:include page="/WEB-INF/jsp/common/script.jsp" />