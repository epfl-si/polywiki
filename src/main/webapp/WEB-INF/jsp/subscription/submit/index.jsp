<%@ taglib uri="/tags/appilis" prefix="a" %>

<%@ page import="ch.epfl.kis.polywiki.form.*" %>

<p>
  <a:message key="subscription.choose"/>
</p>

<%
  new SubscriptionForm(pageContext).print();
%>