<%@ taglib uri="/tags/appilis" prefix="a" %>
<a:boxMessage type="success" message="public.account.logout.confirmation"/>
<ul>
  <a:a href="/" message="common.backToHomepage" li="true"/>
</ul>
<%-- hack to logout from the tequila server --%>
<img style="display:none;" alt="" src="https://tequila.epfl.ch/logout"/>