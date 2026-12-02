/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.pageArchive;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import ch.epfl.kis.polywiki.service.PageArchiveService;

/**
 * PageArchiveDiffController
 */

@Controller
@RequestMapping("/private/pageArchive/diff.go")
public class PageArchiveDiffController extends PrivateNoTokenController
{
  private static final DiffService _diffService = Factory.get(DiffService.class);
  private static final PageArchiveService _pageArchiveService = Factory.get(PageArchiveService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    long[] ids = getLongsParameter("ids");

    if (ids == null || ids.length != 2)
    {
      return redirect("/private/pageArchive/list.go?id=" + getIdParameter());
    }

    PageArchive page1 = _pageArchiveService.get(ids[0]);
    PageArchive page2 = _pageArchiveService.get(ids[1]);

    if (page1 == null || page2 == null)
    {
      return page404();
    }

    // page1 should be the older page
    if (page1.getId() > page2.getId())
    {
      PageArchive newer = page1;

      page1 = page2;
      page2 = newer;
    }

    Page original = page1.getOriginalPage();

    if (original == null)
    {
      return page404();
    }

    Wiki wiki = original.getWiki();

    if (wiki == null)
    {
      return page404();
    }

    setAttribute("wiki", wiki);

    // security check
    if (!SecurityService.canReadWiki(wiki))
    {
      return page403();
    }

    // the 2 pages should belong to the same Wiki,
    // otherwise it's a security break attempt
    if (page2.getWikiId() != page1.getWikiId())
    {
      return page403();
    }

    setAttribute("page", original);
    setAttribute("page1", page1);
    setAttribute("page2", page2);

    return null;
  }

  @Override
  public String afterSecurityCheck() throws Exception
  {
    PageArchive page1 = (PageArchive) getAttribute("page1");
    PageArchive page2 = (PageArchive) getAttribute("page2");

    String result = _diffService.makeDiffHtml(page1, page2, getLocale());

    setAttributeUnescaped("result", result);

    return VIEW_INDEX;
  }

  @Override
  public Class<?> getDefaultService()
  {
    return PageArchiveService.class;
  }

  @Override
  public String getDefaultViewBase()
  {
    return "pageArchive/diff";
  }

  @Override
  public String getDefaultMenu()
  {
    return "wikiSidebar";
  }
}
