/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.validator;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;

import java.util.*;

/**
 * WikiValidator
 */
public class WikiValidator extends Validator
{
  /**
   * The reserved names for wiki names, because of urls issues.
   */
  public static final String[] RESERVED_NAMES = {"favicon.ico", "index.jsp", "noindex", "private", "public", "robots.txt", "rss"};

  public WikiValidator(Object object, Map<String, Object> values, int mode, Locale locale)
  {
    super(object, values, mode, locale);

    attribute("label");

    attribute("name");

    if (!attributeHasError())
    {
      checkName();
    }

    attribute("templateId");
    intEnum("wiki.templateId.label");
    attribute("themeId");
    intEnum("wiki.themeId.label");
    attribute("isPublic");
    isBoolean();
    attribute("description");
  }

  /**
   * Checks the name.
   */
  private void checkName()
  {
    String name = getValueAsString("name");

    // if we are in update mode and the name
    // didn't change the validation stops
    if (isUpdateMode())
    {
      Wiki wiki = (Wiki) getObject();

      if (name.equals(wiki.getName()))
      {
        return;
      }
    }

    // must not be a reserved name
    if (ArrayUtil.contains(name, RESERVED_NAMES))
    {
      error("error.wiki.name.reserved");

      return;
    }

    // Must not be already taken
    if (Factory.get(WikiService.class).byName(name) != null)
    {
      error("error.wiki.name.alreadyTaken");

      return;
    }
  }
}