<%@ page import="ch.epfl.kis.polywiki.form.*" %>
<%@ page import="com.appilis.core.form.*" %>
<%
  new CommentForm(pageContext, Form.MODE_INSERT).print();
%>