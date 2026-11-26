/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.validator;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.system.Factory;
import com.appilis.core.system.*;
import com.appilis.core.validator.*;

import java.util.*;

/**
 * PageValidator
 */
public class PageValidator extends Validator
{
  private Wiki _wiki;

  private static final PageService _pageService = Factory.get(PageService.class);

  private static final String[] PAGE_RESERVED_NAMES = {Page.SITEMAP_NAME, "document", Page.DOCUMENTS_NAME};

  public PageValidator(Object object, Wiki wiki, Map<String, Object> values, int mode, Locale locale)
  {
    super(object, values, mode, locale);

    _wiki = wiki;

    attribute("title");

    attribute("content");

    if (isInsertMode())
    {
      attribute("wikiId");

      is((int) _wiki.getId());
    }

    checkName();
  }

  /**
   * Checks the page name.
   *
   * @return just for flow control.
   */
  private String checkName()
  {
    attribute("name");

    if (attributeHasError())
    {
      return null;
    }

    String name = getValidatingValue();

    if (isInsertMode() && _pageService.byNameAndWiki(name, _wiki) != null)
    {
      return error("error.page.name.alreadyTaken");
    }

    name = trim();

    // must match the regexp
    if (!name.matches(Constants.PAGE_NAME_REGEXP))
    {
      return error("error.page.name.invalid");
    }

    // cannot be a reserved name
    for (String reserved : PAGE_RESERVED_NAMES)
    {
      if (name.equals(reserved) || name.startsWith(reserved + "/"))
      {
        return error("error.page.name.reserved", reserved);
      }
    }

    // cannot start or end with /
    if (name.charAt(0) == '/' || name.charAt(name.length() - 1) == '/')
    {
      return error("error.page.name.noSlash");
    }

    return null;
  }
}