<%@ taglib uri="/tags/polywiki" prefix="a" %>
<%@ taglib uri="/tags/c" prefix="c" %>
<p>
 <a:message key="file.folder"/> : ${linkedPath}
</p>

<p>
  <a:message key="file.folder.empty"/>
</p>

<%@ include file="/WEB-INF/jsp/file/list/edit/newData.jsp" %>