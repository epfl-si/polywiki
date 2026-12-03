<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<a:countMessage singular="maskedWikilist.singular" plural="maskedWikilist.plural"/>
<a:lister>
  <form name="lister" action="${pageContext.request.contextPath}/private/maskedWiki/delete.go" method="post">
    <a:token/>
    <table class="table">
      <thead>
      <tr>
        <a:listerSelectAllHeader formName="lister" helpText="common.selectAll"/>
        <a:listerHeader name="wikiLabel" label="maskedWiki.wikiLabel.label" width="100%" sortable="true"/>
      </tr>
      </thead>
      <c:forEach items="${a6Objects}" var="maskedWiki">
        <tr>
          <td>
            <input type="checkbox" name="id" value="${maskedWiki.id}"/>
          </td>
          <td>
            <a:a href="/private/wiki/manage.go?id=${maskedWiki.wikiId}">${maskedWiki.wikiLabel}</a:a>
          </td>
        </tr>
      </c:forEach>
    </table>
    <p>
      <input type="submit" id="submitUnmaskWiki" value="<a:message key="common.unmask" />"/>
    </p>
  </form>
</a:lister>