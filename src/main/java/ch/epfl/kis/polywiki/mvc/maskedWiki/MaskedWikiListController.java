/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.maskedWiki;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.system.*;

import java.util.*;

/**
 * MaskedWikiListController
 */
@ControllerMeta
    (
        objectType = "maskedWiki",
        path = "/private/maskedWiki/list.go",
        navigation = {
            "wiki.my:/private/wiki/my.go",
            "maskedWiki.plural"},
        sort = "wikiLabel"
    )
public class MaskedWikiListController extends ListController
{
  private static final MaskedWikiService _maskedWikiService = Factory.get(MaskedWikiService.class);

  @Override
  public String securityCheck(Object object) throws Exception
  {
    // no need for a special security check because
    // the Controller is tied to the user
    return null;
  }

  @Override
  protected List find(String sort, int offset, int limit) throws Exception
  {
    List<MaskedWiki> objects = _maskedWikiService.byUser(SecurityService.getUser());

    setAttribute(ATTRIBUTE_OBJECTS, objects);

    return objects;
  }

  @Override
  protected long count() throws Exception
  {
    Collection<MaskedWiki> objects = (Collection<MaskedWiki>) getAttribute(ATTRIBUTE_OBJECTS);

    return objects.size();
  }
}