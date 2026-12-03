<%@ taglib uri="/tags/polywiki" prefix="a" %>
<script type="text/javascript">
  
  var needToConfirm = true;
      
  window.onbeforeunload = confirmExit;

  function confirmExit()
  {
    var isDirty = CKEDITOR.instances.pageFormContent.checkDirty();

    if (needToConfirm && isDirty)
    {
      return "<a:message key="page.quit.confirm"/>";
    }
  }

  function handleCancel()
  {
    var result = confirm("<a:message key="page.cancel.confirm"/>");

    if (result)
    {
      needToConfirm = false;
      return true;
    }

    return false;
  }
</script>