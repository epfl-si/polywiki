<script type="text/javascript" src="/static/ckeditor/4.5.8/ckeditor.js"></script>
<script type="text/javascript">
  CKEDITOR.replace('pageFormContent',
  {
    on :
    {
      instanceReady : function(ev)
      {
        var w = this.dataProcessor.writer;

        w.indentationChars = '  ',
            w.setRules('h1', {indent:false,breakBeforeOpen:true,breakAfterOpen:false,breakBeforeClose:false,breakAfterClose:true}),
            w.setRules('h2', {indent:false,breakBeforeOpen:true,breakAfterOpen:false,breakBeforeClose:false,breakAfterClose:true}),
            w.setRules('h3', {indent:false,breakBeforeOpen:true,breakAfterOpen:false,breakBeforeClose:false,breakAfterClose:true}),
            w.setRules('h4', {indent:false,breakBeforeOpen:true,breakAfterOpen:false,breakBeforeClose:false,breakAfterClose:true}),
            w.setRules('p', {indent:true,breakBeforeOpen:true,breakAfterOpen:true,breakBeforeClose:true,breakAfterClose:true}),
            w.setRules('div', {indent:true,breakBeforeOpen:true,breakAfterOpen:true,breakBeforeClose:true,breakAfterClose:true}),
            w.setRules('li', {indent:false,breakBeforeOpen:true,breakAfterOpen:false,breakBeforeClose:false,breakAfterClose:true}),
            w.setRules('td', {indent:false,breakBeforeOpen:true,breakAfterOpen:false,breakBeforeClose:false,breakAfterClose:true}),
            w.setRules('th', {indent:false,breakBeforeOpen:true,breakAfterOpen:false,breakBeforeClose:false,breakAfterClose:true});
      }
    },

    language : '${a6Locale}',
    contentsCss : '${wiki.editorCss}',
    filebrowserImageBrowseUrl : '/private/file/list.go?id=${wiki.id}&mode=editor',
    filebrowserImageBrowseLinkUrl : '/private/page/sitemap.go?wikiId=${wiki.id}&mode=editor',
    filebrowserBrowseUrl : '/private/page/sitemap.go?wikiId=${wiki.id}&mode=editor'
  });
</script>