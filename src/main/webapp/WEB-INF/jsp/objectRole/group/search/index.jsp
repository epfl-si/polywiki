<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<jsp:include page="../common/search.jsp"/>
<a:countMessage count="${countSearches}"
                singular="objectRole.group.search.singular"
                plural="objectRole.group.search.plural"/>
<table class="table">
  <thead>
  <tr>
    <th><a:message key="objectRole.principalLabel.label"/></th>
    <th><a:message key="common.description"/></th>
  </tr>
  </thead>
  <tbody>
  <c:forEach items="${searches}" var="group">
    <tr>
      <td><a:a href="/private/objectRole/insert.go?objectId=${objectRoleBusinessObject.id}&groupId=${group.name}">${group.groupname}</a:a></td>
      <td><a:a href="/private/objectRole/insert.go?objectId=${objectRoleBusinessObject.id}&groupId=${group.name}">${group.label}</a:a></td>
    </tr>
  </c:forEach>
  </tbody>
</table>
<jsp:include page="../select/list.jsp"/>