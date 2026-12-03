<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<p>
  <a:countMessage singular="objectRole.group.my.singular" plural="objectRole.group.my.plural"/>
</p>
<table class="table">
  <thead>
  <tr>
    <th><a:message key="objectRole.principalLabel.label"/></th>
    <th><a:message key="common.description"/></th>
  </tr>
  </thead>
  <tbody>
  <c:forEach items="${a6Objects}" var="group">
    <tr>
      <td><a:a id="objectRoleAddGroup${group.name}"
          href="/private/objectRole/insert.go?objectId=${objectRoleBusinessObject.id}&groupId=${group.name}">${group.groupname}</a:a></td>
      <td><a:a
          href="/private/objectRole/insert.go?objectId=${objectRoleBusinessObject.id}&groupId=${group.name}">${group.label}</a:a></td>
    </tr>
  </c:forEach>
  </tbody>
</table>