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
 * PageArchiveRevertController
 */

@Controller
@RequestMapping("/private/pageArchive/revert.go")
public class PageArchiveRevertController extends DeleteSingleController
{
  private static final PageService _pageService = Factory.get(PageService.class);
  private static final PageArchiveService _pageArchiveService = Factory.get(PageArchiveService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    PageArchive archive = (PageArchive) object;

    Wiki wiki = archive.getWiki();

    setAttribute("wiki", wiki);

    if (!SecurityService.canEditWiki(wiki))
    {
      return page403();
    }

    // needed for the menu
    Page page = archive.getOriginalPage();

    setAttribute("page", page);

    setAttribute("archive", archive);

    return null;
  }

  @Override
  protected Object get(long id) throws Exception
  {
    return _pageArchiveService.get(id);
  }

  @Override
  protected void delete(Object object) throws Exception
  {
    PageArchive archive = (PageArchive) object;

    _pageService.revert(archive.getId());
  }

  @Override
  public String getCancelView() throws Exception
  {
    PageArchive archive = _pageArchiveService.get(getIdParameter());

    if (archive == null)
    {
      return page404();
    }

    return redirect("/private/pageArchive/list.go?id=" + archive.getPageId());
  }

  @Override
  public String getSuccessView()
  {
    successMessageSession("pageArchive.revert.success");

    return redirectEl("/private/pageArchive/list.go?id=${page.id}");
  }

  @Override
  public Class<?> getDefaultService()
  {
    return PageArchiveService.class;
  }

  @Override
  public String getDefaultViewBase()
  {
    return "pageArchive/revert";
  }

  @Override
  public String getDefaultSuccess()
  {
    return "/private/pageArchive/list.go?id=${page.id}";
  }
}
