<%@ taglib uri="/tags/polywiki" prefix="a"%>

<h3><a:message key="search.public"/></h3>

<form id="publicSearch" action="https://search.epfl.ch/webadv.action">
  <input type="hidden" name="as_sitesearch" value="wiki.epfl.ch"/>
  <p>
    <input type="text" name="as_q" id="homepageSearch"/><input type="submit" value=" Go! " />
  </p>
</form>