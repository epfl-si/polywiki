<script type="text/javascript ">
  function handleChange()
  {
    handleUploadSubmit();
    document.upload.submit();
  }
  function handleUploadSubmit()
  {
    document.upload.uploadSubmit.disabled = true;
    document.getElementById("activity").style.display = "inline";
  }
</script>
<table>
  <tr>
    <td>
      <form name="upload" method="post" action="${pageContext.request.contextPath}/private/file/upload.go" enctype="multipart/form-data" onsubmit="handleUploadSubmit()">
        <a:message key="file.newFile"/> : <input type="file" name="file" onchange="handleChange()"/>
        <input type="hidden" name="mode" value="${mode}"/>
        <input type="hidden" name="id" value="${wiki.id}"/>
        <input type="hidden" name="path" value="${path}"/>
        <input type="submit" name="uploadSubmit" value=" Ok ">
        <img style="display:none" id="activity" src="${pageContext.request.contextPath}/static/images/activity.gif" alt=""/>
      </form>
    </td>
    <td style="text-align: right">
      <form method="post" action="${pageContext.request.contextPath}/private/file/createDirectory.go">
        <a:message key="file.newFolder"/> :
        <input type="text" name="name" id="textFolderName" size="8"/>
        <input type="hidden" name="id" value="${wiki.id}"/>
        <input type="hidden" name="mode" value="${mode}"/>
        <input type="hidden" name="path" value="${path}"/>
        <input type="submit" id="buttonNewFolder" value=" Ok ">
      </form>
    </td>
  </tr>
</table>