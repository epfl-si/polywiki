/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.pageArchive;

import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.system.*;

/**
 * PageArchiveViewController
 */
@ControllerMeta
    (
        service = PageArchiveService.class,
        menu = "wikiSidebar"
    )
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
}