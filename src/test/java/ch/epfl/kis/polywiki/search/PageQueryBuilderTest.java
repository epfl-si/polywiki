/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.search;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.system.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

/**
 * PageQueryBuilderTestCase
 */
public class PageQueryBuilderTest extends BaseWikiTest
{
  private WikiService _wikiService;

  @BeforeEach
  public void setUp() throws Exception
  {
    super.setUp();

    _wikiService = Factory.get(WikiService.class);
  }

  /**
   * testBuildFullTextQuery
   *
   * @throws Exception on error.
   */
  @Test
  public void buildFullTextQuery() throws Exception
  {
    User user = setValidUserContext();

    Collection<Wiki> wikis = _wikiService.byUser(user, false);

    Map<String, Object> parameters = new HashMap<String, Object>();
    parameters.put(SearchService.PARAMETER_WORDS, "des");

    String query = SearchService.fullTextQuery(parameters, wikis, false);

    debug(query);
  }
}