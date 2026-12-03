<%@ taglib uri="/tags/polywiki" prefix="a" %>
<form action="${pageContext.request.contextPath}/private/page/search/byUser.go" id="searchByUserForm">
  <p>
    <a:message key="wiki.my.search"/> : <input type="text" name="q" value="${q}" id="searchByUserQ"> <input type="submit" value=" Go! " id="searchByUserSubmitButton">
  </p>
</form>
<p>
  <a:message key="search.list.empty" />
</p>
<p>
  <strong><a:message key="search.advices"/> :</strong>
</p>
<ul>
  <li><a:message key="search.advice.spelling" /></li>
  <li><a:message key="search.advice.moreGenericWords" /></li>
</ul>