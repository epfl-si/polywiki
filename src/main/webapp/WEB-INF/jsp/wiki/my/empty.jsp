<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<a:flashMessage/>
<p>
  <a:message key="wiki.list.empty" />. ${maskedMessage}
</p>
<ul>
  <a:a href="/private/wiki/insert.go" message="wiki.insert" li="true"/>
</ul>