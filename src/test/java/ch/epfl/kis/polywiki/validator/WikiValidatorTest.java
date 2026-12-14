/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.validator;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.validator.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

/**
 * WikiValidatorTest
 */
public class WikiValidatorTest extends ValidatorTest
{
  @BeforeEach
  public void setUp() throws Exception
  {
    super.setUp();
  }

  /**
   * testAttributes
   */
  @Test
  public void attributes()
  {
    WikiService _wikiService = Factory.get(WikiService.class);

    Wiki wiki = _wikiService.last();

    // label
    setValidatingAttribute("label");
    rejectEmpty();
    reject("-abc");
    reject("a" + StringUtil.randomString(64).toLowerCase());

    accept("aaa", "Aaa");
    accept(StringUtil.randomString(8));
    accept("This is a pefectly fine label");

    // name
    setValidatingAttribute("name");
    reject(wiki.getName());
    rejectEmpty();
    reject("a&b");
    reject("-abc");
    reject("abc-");
    reject("-abc-");
    reject(".abc");
    reject("abc.");
    reject(".abc.");
    reject("a" + StringUtil.randomString(64).toLowerCase());

    for (String reserved : WikiValidator.RESERVED_NAMES)
    {
      reject(reserved);
    }

    accept("THISISINCAPS", "thisisincaps");
    accept("a.b.c.d.e.f.g.h.i.j.k");
    accept("a-" + StringUtil.randomString(16));

    // templateId
    setValidatingAttribute("templateId");
    rejectEmpty();
    accept("1");
    accept("2");
    reject("a");
    reject("12345678");

    // themeId
    setValidatingAttribute("themeId");
    accept(null);
    accept("1");
    accept("2");
    reject("a");
    reject("12345678");

    // isPublic
    setValidatingAttribute("isPublic");
    accept(null);
    accept("true");
    accept("false");

    // description
    setValidatingAttribute("description");
    rejectEmpty();
    reject("-abc");
  }

  @Override
  protected Validator getValidator(Map<String, Object> values, int mode)
  {
    Wiki wiki = DataGenerator.wiki();

    return new WikiValidator(wiki, values, mode, ApplicationResources.getDefaultLocale());
  }
}
