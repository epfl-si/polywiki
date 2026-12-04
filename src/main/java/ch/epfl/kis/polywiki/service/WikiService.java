/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.validator.*;
import ch.epfl.kis.polywiki.role.ObjectRole;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.util.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Service class for Wikis.
 *
 * @see ch.epfl.kis.polywiki.model.Wiki
 */
@ServiceMeta
    (
        objectType = "wiki",
        objectClass = Wiki.class,
        validator = WikiValidator.class
    )
public class WikiService extends BusinessObjectService
{
  private static final IFileService _fileService = Factory.get("fileService.class");
  private static final PageService _pageService = Factory.get(PageService.class);
  private static final MaskedWikiService _maskedWikiService = Factory.get(MaskedWikiService.class);

  /**
   * Inserts the given Wiki into the system.
   *
   * @param wiki the Wiki to insert.
   * @return the inserted Wiki.
   */
  public synchronized Wiki insert(Wiki wiki)
  {
    // security check
    SecurityService.checkInsertWiki();

    User user = SecurityService.getUser();

    // system set attributes
    wiki.setCreated(new Date());
    wiki.setUserId(user.getName());
    wiki.setUserLabel(user.getLabel());
    wiki.setFootprint(SecurityService.getISecurityContext().getFootprint());

    format(wiki);

    _datastore.insert(wiki);

    postInsert(wiki);

    return wiki;
  }

  /**
   * Updates the given Wiki.
   *
   * @param wiki the Wiki to update.
   */
  public void update(Wiki wiki) throws IOException
  {
    // security check
    SecurityService.checkAdminWiki(wiki);

    format(wiki);

    Wiki old = get(wiki.getId());

    // rename the Wiki if needed
    if (!old.getName().equals(wiki.getName()))
    {
      handleRename(wiki, old.getName());
    }

    _datastore.update(wiki);

    postUpdate(wiki);
  }

  /**
   * Delete the given wiki from the system.
   *
   * @param wiki the wiki to delete.
   * * @throws IOException on IO error.
   */
  public void delete(Wiki wiki) throws IOException
  {
    // security check
    SecurityService.checkAdminWiki(wiki);

    preDelete(wiki);

    _datastore.delete(wiki);
  }

  /**
   * Returns the wiki having the given id or null if it doesn't exist.
   *
   * @param id the wiki id.
   * @return the wiki having the given id or null if it doesn't exist.
   */
  public Wiki get(long id)
  {
    return _datastore.get(Wiki.class, id);
  }

  /**
   * Returns the wiki having the given id or null if it doesn't exist.
   *
   * @param id the wiki id.
   * @return the wiki having the given id or null if it doesn't exist.
   */
  public Wiki get(String id)
  {
    try
    {
      return _datastore.get(Wiki.class, Integer.parseInt(id));
    }
    catch (NumberFormatException e)
    {
      return null;
    }
  }

  /**
   * Returns the wiki having the given name.
   *
   * @param name the name.
   * @return the wiki having the given name or null if it doesn't exist.
   */
  public Wiki byName(String name)
  {
    return _datastore.firstByAttribute(Wiki.class, "name", name);
  }

  /**
   * Returns the wikis where the given user has at least an editor access.
   *
   * @param user the user.
   * @param includeMasked if true includes also the wikis the user has masked.
   * @return the wikis where the given user has at least an editor access.
   */
  public List<Wiki> byUser(User user, boolean includeMasked)
  {
    // first we search the Wikis directly affected to the user
    String userQuery = "SELECT * FROM objectRole WHERE principalName = ? AND principalClassName = ? AND businessObjectClassName = ? AND role != ?";
    Object[] attributes = new Object[]{user.getName(), user.getClass().getName(), Wiki.class.getName(), SecurityService.ROLE_READER};

    Map<String, Wiki> wikisMap = new TreeMap<>();

    List<ObjectRole> objectRoles = _datastore.byQuery(ObjectRole.class, userQuery, attributes);

    // then to his groups
    Collection<Group> groups = user.getGroups();

    if (groups != null && !groups.isEmpty())
    {
      StringBuilder groupQuery = new StringBuilder("SELECT * FROM objectRole WHERE principalName IN (");

      for (Group group : groups)
      {
        groupQuery.append("'").append(group.getName()).append("',");
      }

      groupQuery.deleteCharAt(groupQuery.length() - 1);

      groupQuery.append(") AND principalClassName IN (?, ?) AND businessObjectClassName = ? AND role != ?");

      Object[] groupAttributes = {LdapGroup.class.getName(), EntraIdGroup.class.getName(), Wiki.class.getName(), SecurityService.ROLE_READER};

      objectRoles.addAll(_datastore.byQuery(ObjectRole.class, groupQuery.toString(), groupAttributes));
    }

    // load the Wikis and order them
    for (ObjectRole role : objectRoles)
    {
      Wiki wiki = get(role.getBusinessObjectId());

      if (wiki == null || wikisMap.containsValue(wiki))
      {
        continue;
      }

      String key = wiki.getLabel();

      if (wikisMap.containsKey(key))
      {
        key += "-a";
      }

      wikisMap.put(key, wiki);
    }

    List<Wiki> wikis = new ArrayList<>(wikisMap.values());

    if (includeMasked)
    {
      return wikis;
    }

    // if we don't want the masked Wikis, we retrieve them are
    // remove them from the results
    List<Wiki> wikisPurged = new ArrayList<>();
    wikisPurged.addAll(wikis);

    List<MaskedWiki> maskeds = _maskedWikiService.byUser(user);

    for (MaskedWiki masked : maskeds)
    {
      for (Wiki wiki : wikis)
      {
        if (wiki.getId() == masked.getWikiId())
        {
          wikisPurged.remove(wiki);
        }
      }
    }

    return wikisPurged;
  }

  /**
   * Returns the public Wikis.
   *
   * @param sort the attribute used to order the Wikis.
   * @param offset the index to start (e.g. 0 to start at the beginning).
   * @param limit the maximum number of objects to return.
   * @return the public wikis.
   */
  public List<Wiki> publicWikis(Sort sort, int offset, int limit)
  {
    return _datastore.byAttribute(Wiki.class, "isPublic", Boolean.TRUE, Sort.toWire(sort), offset, limit);
  }

  /**
   * Returns the number of public Wikis.
   *
   * @return the number of public Wikis.
   */
  public long countPublicWikis()
  {
    return _datastore.countByAttribute(Wiki.class, "isPublic", Boolean.TRUE);
  }

  /**
   * Returns the public Wikis matching the given query (search is done in label and description).
   *
   * @param query the query.
   * @param sort the attribute used to order the wikis.
   * @param offset the index to start (e.g. 0 to start at the beginning).
   * @param limit the maximum number of objects to return.
   * @return the public Wikis matching the given query (search is done in label and description).
   */
  public List<Wiki> byKeyword(String query, Sort sort, int offset, int limit)
  {
    String fullTextQuery = buildFullTextQuery(query, false);

    return _datastore.byQuery(Wiki.class, fullTextQuery, null, Sort.toWire(sort), offset, limit);
  }

  /**
   * Returns the number of public wikis matching the given query (search is done in label and description).
   *
   * @param query the query.
   * @return the number of public wikis matching the given query (search is done in label and description).
   */
  public long countByKeyword(String query)
  {
    String fullTextQuery = buildFullTextQuery(query, true);

    return _datastore.countByQuery(fullTextQuery, null);
  }

  /**
   * Returns the last inserted Wiki (for test cases).
   *
   * @return the last inserted Wiki (for test cases).
   */
  public Wiki last()
  {
    return _datastore.last(Wiki.class);
  }

  /**
   * Formats the given wiki before inserting / updating it.
   *
   * @param wiki the wiki to format.
   */
  protected void format(Wiki wiki)
  {
    // name
    String name = Util.clean(wiki.getName());
    name = name.toLowerCase();
    wiki.setName(name);

    // label
    String label = Util.clean(wiki.getLabel());
    label = StringUtil.upperCaseFirstChar(label);
    wiki.setLabel(label);

    // description
    String description = Util.clean(wiki.getDescription());
    wiki.setDescription(description);

    // css url
    String cssUrl = Util.clean(wiki.getCssUrl());
    wiki.setCssUrl(cssUrl);

    // head
    String head = Util.clean(wiki.getHead());
    wiki.setHead(head);

    // footer
    String footer = Util.clean(wiki.getFooter());
    wiki.setFooter(footer);
  }

  /**
   * Returns the full text query according to the given parameters.
   *
   * @param query the query.
   * @param countQuery true if you want a count query (SELECT COUNT(*)... ), false othewise.
   * @return the full text query according to the given parameters.
   */
  private static String buildFullTextQuery(String query, boolean countQuery)
  {
    StringBuilder result = new StringBuilder();

    if (countQuery)
    {
      result.append("SELECT COUNT(*) ");
    }
    else
    {
      result.append("SELECT * ");
    }

    query = StringUtil.alphanumeric(query, Constants.QUERY);

    StringBuilder search = new StringBuilder();

    for (String word : query.split(" "))
    {
      search.append("+").append(word).append(" ");
    }

    // the search terms travel Base64-armored: the SQL literal can only ever
    // contain the Base64 alphabet, so no input byte can alter the statement.
    // MariaDB decodes the terms server-side with FROM_BASE64; the CONVERT
    // turns the decoded bytes into a proper utf8mb4 string, which the server
    // then coerces to the index charset exactly like a plain literal.
    String armored = Base64.getEncoder().encodeToString(search.toString().getBytes(StandardCharsets.UTF_8));

    result.append("FROM wiki ");
    result.append("WHERE isPublic = 1 ");
    result.append("AND ");
    result.append("MATCH (label,description) AGAINST (CONVERT(FROM_BASE64('" + armored + "') USING utf8mb4) IN BOOLEAN MODE)");

    return result.toString();
  }

  /**
   * Handles the fact that the given Wiki is renamed.
   *
   * @param wiki the Wiki.
   * @param oldName the old name.
   * @throws IOException on IO error.
   */
  private void handleRename(Wiki wiki, String oldName) throws IOException
  {
    // moves the wiki root
    _fileService.moveRoot(oldName, wiki.getName());

    String oldUrl = Constants.SITE_BASE_URL_SECURE + "/" + oldName;
    String newUrl = wiki.getAbsoluteUrl();

    // first replace all the links starting with the old url (/*),
    // hence the directory = true
    _pageService.replaceLinks(wiki.getId(), true, oldUrl, newUrl);

    // next replace the links to the home page (without a slash at
    // the end, hence the directory = false)
    _pageService.replaceLinks(wiki.getId(), false, oldUrl, newUrl);
  }
}