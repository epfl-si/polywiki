/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;

import java.nio.charset.StandardCharsets;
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
   * The search terms travel Base64-armored: the SQL literal can only ever
   * contain the Base64 alphabet, so no input byte can alter the statement.
   * MariaDB decodes the terms server-side with FROM_BASE64; the CONVERT turns
   * the decoded bytes into a proper utf8mb4 string, which the server then
   * coerces to the index charset exactly like a plain literal.
   *
   * @param parameters the query parameters.
   * @return the full text match clause according to the given parameters.
   */
  private static String fullTextMatchClause(Map parameters)
  {
    String words = (String) parameters.get(PARAMETER_WORDS);

    // cleanup
    words = StringUtil.alphanumeric(words, Constants.QUERY);

    StringBuilder search = new StringBuilder();

    StringTokenizer tokenizer = new StringTokenizer(words, " ");

    while (tokenizer.hasMoreTokens())
    {
      // for now we use +
      search.append('+');
      search.append('"');
      search.append(tokenizer.nextToken());
      search.append('"');

      if (tokenizer.hasMoreTokens())
      {
        search.append(' ');
      }
    }

    String armored = Base64.getEncoder().encodeToString(search.toString().getBytes(StandardCharsets.UTF_8));

    return " MATCH (title,content) AGAINST (CONVERT(FROM_BASE64('" + armored + "') USING utf8mb4) IN BOOLEAN MODE)";
  }
}