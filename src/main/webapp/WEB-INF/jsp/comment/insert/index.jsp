<%@ page import="ch.epfl.kis.polywiki.form.*" %>
<%@ page import="ch.epfl.kis.polywiki.form.*" %>
<%
  new CommentForm(pageContext, Form.MODE_INSERT).print();
%>