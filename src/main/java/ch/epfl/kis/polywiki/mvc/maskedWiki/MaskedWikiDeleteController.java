/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.maskedWiki;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.system.*;

/**
 * MaskedWikiDeleteController
 */
@ControllerMeta
    (
        path = "/private/maskedWiki/delete.go",
        objectType = "maskedWiki"
    )
public class MaskedWikiDeleteController extends DeleteWithoutConfirmationController
{
  private static final MaskedWikiService _maskedWikiService = Factory.get(MaskedWikiService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    MaskedWiki masked = (MaskedWiki) object;

    User user = SecurityService.getUser();

    if (!masked.getUserId().equals(user.getName()))
    {
      return page403();
    }

    return null;
  }

  @Override
  public Object get(long id) throws Exception
  {
    return  _maskedWikiService.get(id);
  }

  @Override
  public void delete(Object object) throws Exception
  {
    _maskedWikiService.delete((MaskedWiki) object);
  }

  @Override
  public String getSuccessView()
  {
    Integer count = (Integer) getAttribute(ATTRIBUTE_COUNT);

    successMessageSession("wiki.unmask.confirmation", count);

    return redirect("/private/wiki/my.go");
  }

  @Override
  public String getCancelView()
  {
    return redirect("/private/maskedWiki/list.go");
  }
}