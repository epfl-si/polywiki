<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<p>
  <a:message key="page.locked.by" arg0="${locker.firstName}" arg1="${locker.lastName}" arg2="${time}"/>.
</p>
<p>
  <a:message key="page.locked.notify" arg0="${user.email}" />.
</p>
<ul>
  <li><a href="${page.absoluteUrl}"><a:message key="page.backToPage" /></a></li>
</ul>