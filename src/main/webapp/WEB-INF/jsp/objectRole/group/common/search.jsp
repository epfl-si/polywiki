<%@ taglib uri="/tags/polywiki" prefix="a" %>
<form name="groupSearch" action="${pageContext.request.contextPath}/private/objectRole/group/search.go">
  <input type="hidden" name="objectId" value="${objectRoleBusinessObject.id}"/>
  <p>
    <label for="q"><a:message key="common.search"/></label> :
    <input type="text" id="q" name="q" value="${q}"/>
    <input type="submit" value=" Go! " id="objectRoleSearchGroup"/>
  </p>
</form>
<a:focus input="groupSearch.q"/>