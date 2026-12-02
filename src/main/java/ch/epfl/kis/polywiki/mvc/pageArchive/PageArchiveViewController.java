/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.pageArchive;

import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import org.springframework.stereotype.Controller;
import ch.epfl.kis.polywiki.service.PageArchiveService;

/**
 * PageArchiveViewController
 */

@Controller
public class PageArchiveViewController extends ViewController
{
  private static final PageArchiveService _pageArchiveService = Factory.get(PageArchiveService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanViewPageArchive(this, getIdParameter());
  }

  @Override
  protected Object get(long id) throws Exception
  {
    return _pageArchiveService.get(id);
  }

  @Override
  public Class<?> getDefaultService()
  {
    return PageArchiveService.class;
  }

  @Override
  public String getDefaultMenu()
  {
    return "wikiSidebar";
  }
}
