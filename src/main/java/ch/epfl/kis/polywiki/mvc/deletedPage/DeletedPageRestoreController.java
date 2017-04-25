/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.deletedPage;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.system.*;

import java.util.*;

/**
 * DeletedPageRestoreController
 */
@ControllerMeta
    (
        objectType = "deletedPage",
        viewBase = "deletedPage/restore",
        navigation = {
            "wiki.my:/private/wiki/my.go",
            "${wiki.label}:/private/wiki/manage.go?id=${wiki.id}",
            "deletedPage.list:/private/deletedPage/list.go?wikiId=${wiki.id}",
            "page.restore"},
        title = "page.restore",
        path = "/private/deletedPage/restore.go"
    )
public class DeletedPageRestoreController extends PrivateNoTokenController
{
  private static final DeletedPageService _deletedPageService = Factory.get(DeletedPageService.class);
  private static final PageService _pageService = Factory.get(PageService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanEditWiki(this, getLongParameter("wikiId"));
  }

  @Override
  public String afterSecurityCheck() throws Exception
  {
    Wiki wiki = (Wiki) getAttribute("wiki");

    int[] ids = getIntsParameter("ids");

    String backUrl = "/private/deletedPage/list.go?wikiId=" + wiki.getId();

    if (ids == null)
    {
      return redirect(backUrl);
    }

    List<DeletedPage> unrestorable = new ArrayList<DeletedPage>();

    for (int id : ids)
    {
      DeletedPage deletedPage = _deletedPageService.byPageId(id);

      if (deletedPage == null)
      {
        continue;
      }

      // security check, all the deleted page should belong to the Wiki
      if (deletedPage.getWikiId() != wiki.getId())
      {
        return redirect(backUrl);
      }

      if (_pageService.canBeRestored(deletedPage))
      {
        _pageService.restore(deletedPage.getPageId());
      }
      else
      {
        unrestorable.add(deletedPage);
      }
    }

    if (unrestorable.isEmpty())
    {
      if (ids.length > 1)
      {
        successMessageSession("deletedPage.restored.plural");
      }
      else
      {
        successMessageSession("deletedPage.restored.singular");
      }

      return redirect(backUrl);
    }

    setAttribute(ATTRIBUTE_OBJECTS, unrestorable);
    setAttribute(ATTRIBUTE_COUNT, unrestorable.size());

    return VIEW_INDEX;
  }
}