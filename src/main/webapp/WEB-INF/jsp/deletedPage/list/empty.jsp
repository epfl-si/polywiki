<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<a:flashMessage/>
<p>
  <a:message key="deletedPage.list.empty" />
</p>
<ul>
  <a:a href="/private/wiki/manage.go?id=${wiki.id}" message="wiki.backToManage" li="true"/>
</ul>