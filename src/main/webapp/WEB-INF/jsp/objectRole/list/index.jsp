<%@ page import="ch.epfl.kis.polywiki.service.*" %>
<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<a:flashMessage/>
<a:countMessage singular="objectRole.list.singular" plural="objectRole.list.plural"/>
<form name="lister" action="${pageContext.request.contextPath}/private/objectRole/delete.go" method="post">
  <input type="hidden" name="objectId" value="${objectRoleBusinessObject.id}"/>
  <a:token/>
  <a:lister>
    <table class="table">
      <thead>
      <tr>
        <a:listerSelectAllHeader formName="lister"/>
        <a:listerHeader name="principalLabel" label="objectRole.principalLabel.label" width="50%" sortable="false"/>
        <a:listerHeader name="role" label="objectRole.role.label" width="30%" sortable="false"/>
        <a:listerHeader name="principalName" label="objectRole.principalName.label" width="20%" sortable="false" align="right"/>
      </tr>
      </thead>
      <tbody>
      <c:forEach items="${a6Objects}" var="objectRole">
        <tr>
          <td>
            <input type="checkbox" name="id" value="${objectRole.id}" id="deleteRoleOf${objectRole.principalName}"/>
          </td>
          <td>
            <%=WebViewService.linkedRole(pageContext, "objectRole")%>
          </td>
          <td>
            <a:a href="/private/objectRole/update.go?id=${objectRole.id}" message="user.role.${objectRole.role}.label" id="updateRoleOf${objectRole.principalName}"/>
          </td>
          <td align="right">${objectRole.principalName}</td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
    <a:listerPages/>
  </a:lister>
  <p>
    <input type="submit" value="<a:message key="common.delete"/>" onclick="this.disabled=true;this.form.submit()" id="objectRoleDeleteSubmitButton"/>
    <input type="hidden" name="objectId" value="${objectRoleBusinessObject.id}"/>
</form>
<ul>
  <a:a href="/private/objectRole/insert.go?objectId=${objectRoleBusinessObject.id}" message="objectRole.insert" li="true"/>
  <a:a href="/private/objectRole/group/select.go?objectId=${objectRoleBusinessObject.id}" message="objectRole.group.insert" li="true"/>
</ul>