<%@ page import="ch.epfl.kis.polywiki.form.*" %>
<%@ page import="com.appilis.core.form.*" %>
<%
  new ObjectRoleForm(pageContext, Form.MODE_UPDATE).print();
%>