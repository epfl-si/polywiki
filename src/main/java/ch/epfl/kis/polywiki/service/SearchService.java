/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;

import java.util.*;

/**
 * SearchService.
 */
public class SearchService
{
  /**
   * The parameter used to specify the words to query.
   */
  public static final String PARAMETER_WORDS = "q";

  /**
   * The parameter used to specify the wiki where to search (mandatory).
   */
  public static final String PARAMETER_WIKI_ID = "wikiId";

  /**
   * Returns the full text query according to the given parameters.
   *
   * @param parameters the query parameters.
   * @param countQuery true if you want a count query (SELECT COUNT(*)... ) false othewise.
   * @return the full text query according to the given parameters.
   */
  public static String fullTextQuery(Map parameters, boolean countQuery)
  {
    StringBuilder query = new StringBuilder();

    if (countQuery)
    {
      query.append("SELECT COUNT(*) ");
    }
    else
    {
      query.append("SELECT * ");
    }

    int wikiId = Integer.parseInt((String) parameters.get(PARAMETER_WIKI_ID));

    query.append("FROM page ");
    query.append("WHERE wikiId = ").append(wikiId).append(" ");
    query.append("AND");
    query.append(fullTextMatchClause(parameters));

    return query.toString();
  }

  /**
   * Returns the full text query according to the given parameters.
   *
   * @param parameters the query parameters.
   * @param wikis the wikis to search in.
   * @param countQuery true if you want a count query (SELECT COUNT(*)... ) false othewise.
   * @return the full text query according to the given parameters.
   */
  public static String fullTextQuery(Map parameters, Collection<Wiki> wikis, boolean countQuery)
  {
    StringBuilder query = new StringBuilder();

    if (countQuery)
    {
      query.append("SELECT COUNT(*) ");
    }
    else
    {
      query.append("SELECT * ");
    }

    query.append("FROM page ");
    query.append("WHERE wikiId IN(");

    for (Wiki wiki : wikis)
    {
      query.append(wiki.getId()).append(",");
    }

    query.deleteCharAt(query.length() - 1);

    query.append(") AND");
    query.append(fullTextMatchClause(parameters));

    return query.toString();
  }

  /**
   * Returns the full text match clause according to the given parameters.
   *
   * @param parameters the query parameters.
   * @return the full text match clause according to the given parameters.
   */
  private static String fullTextMatchClause(Map parameters)
  {
    StringBuilder result = new StringBuilder(" MATCH (title,content) AGAINST ('");

    String words = (String) parameters.get(PARAMETER_WORDS);

    // cleanup
    words = StringUtil.alphanumeric(words, Constants.QUERY);

    StringTokenizer tokenizer = new StringTokenizer(words, " ");

    while (tokenizer.hasMoreTokens())
    {
      // for now we use +
      // the quotes are doubled: the token goes into a single-quoted SQL literal
      result.append('+');
      result.append("\"");
      result.append(tokenizer.nextToken().replace("'", "''"));
      result.append("\"");

      if (tokenizer.hasMoreTokens())
      {
        result.append(' ');
      }
    }

    result.append("' IN BOOLEAN MODE)");

    return result.toString();
  }
}