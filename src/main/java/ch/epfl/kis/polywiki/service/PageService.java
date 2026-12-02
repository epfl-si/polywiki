/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;
import ch.epfl.kis.polywiki.validator.*;
import com.appilis.core.service.*;
import ch.epfl.kis.polywiki.system.Factory;
import com.appilis.core.system.*;
import org.apache.commons.beanutils.*;
import org.slf4j.*;

import java.io.*;
import java.util.*;

/**
 * PageService lets you manage Pages.
 */
@ServiceMeta
    (
        objectType = "page",
        objectClass = Page.class,
        validator = PageValidator.class
    )
public class PageService extends BusinessObjectService
{
  /**
   * The log.
   */
  private static final Logger _log = LoggerFactory.getLogger(PageService.class);

  private static final String QUERY_LAST_PUBLIC = "SELECT * FROM page AS page, " +
      " wiki AS wiki " +
      " WHERE page.wikiId = wiki.id " +
      " AND wiki.isPublic = 1";

  private static final PageArchiveService _pageArchiveService = Factory.get(PageArchiveService.class);
  private static final DeletedPageService _deletedPageService = Factory.get(DeletedPageService.class);

  /**
   * Insert the given Page into the system.
   *
   * @param page the Page to insert.
   * @return the inserted Page.
   */
  public Page insert(Page page)
  {
    // security check
    SecurityService.checkEditWiki(page.getWiki());

    setCommonAttributes(page);

    format(page);

    _datastore.insert(page);

    _pageArchiveService.archive(page, PageArchive.ACTION.insert);

    postInsert(page);

    return page;
  }

  /**
   * Updates the given Page.
   *
   * @param page the Page to update.
   */
  public void update(Page page)
  {
    // security check
    SecurityService.checkEditWiki(page.getWiki());

    setCommonAttributes(page);

    format(page);

    _datastore.update(page);

    PageArchive lastRevision = _pageArchiveService.getLastRevision(page);

    if (lastRevision != null)
    {
      handlePageRename(page, lastRevision);
    }

    _pageArchiveService.archive(page, PageArchive.ACTION.update);

    postUpdate(page);
  }

  /**
   * Deletes the given Page from the system.
   *
   * @param page the Page to delete.
   */
  public void delete(Page page)
  {
    // security check
    SecurityService.checkEditWiki(page.getWiki());

    // it's important to set the common attributes for the archive version
    setCommonAttributes(page);

    preDelete(page);

    _deletedPageService.handleDeletion(page);

    _pageArchiveService.archive(page, PageArchive.ACTION.delete);

    _datastore.delete(page);

    postDelete(page);
  }

  /**
   * Restores the given Page into the system.
   *
   * @param pageId the Page to restore.
   * @return the restored Page.
   */
  public Page restore(long pageId)
  {
    try
    {
      DeletedPage deletedPage = _deletedPageService.byPageId(pageId);

      if (deletedPage == null)
      {
        throw new IllegalArgumentException("No page with id #" + pageId);
      }

      // security check
      SecurityService.checkEditWiki(deletedPage.getWiki());

      // we reinsert the Page in the system
      Page page = new Page();

      BeanUtils.copyProperties(page, deletedPage);

      setCommonAttributes(page);

      format(page);

      _datastore.insert(page);

      // because it's a new page the id has been incremented automatically,
      // we must revert it to the previous value. We have to use raw SQL
      // for that.
      String sqlUpdate = "UPDATE page SET id = " + pageId + " WHERE id = " + page.getId();

      _datastore.sqlUpdate(sqlUpdate);

      page.setId((int) pageId);

      _pageArchiveService.archive(page, PageArchive.ACTION.restore);

      _deletedPageService.delete(deletedPage);

      postInsert(page);

      return page;
    }
    catch (Exception e)
    {
      throw new RuntimeException(e);
    }
  }

  /**
   * Reverts the Page data to the given revision id.
   *
   * @param revisionId revision to revert.
   */
  public void revert(long revisionId)
  {
    PageArchive archive = _pageArchiveService.get(revisionId);

    // parameters check
    assert archive != null : revisionId + " is not a valid PageArchive id";

    // security check
    SecurityService.checkEditWiki(archive.getWiki());

    Page page = archive.getOriginalPage();

    // revert the content
    page.setContent(archive.getContent());
    page.setName(archive.getName());
    page.setTitle(archive.getTitle());

    setCommonAttributes(page);

    format(page);

    _datastore.update(page);

    _pageArchiveService.archive(page, PageArchive.ACTION.revert);

    postUpdate(page);
  }

  /**
   * Returns true if the Page having the given id can be restored.
   *
   * @param pageId the Page id.
   * @return true if the Page having the given id can be restored.
   */
  public boolean canBeRestored(long pageId)
  {
    DeletedPage deletedPage = _deletedPageService.byPageId(pageId);

    return canBeRestored(deletedPage);
  }

  /**
   * Returns true if the given DeletedPage can be restored.
   *
   * @param deletedPage the DeletedPage
   * @return true if the given DeletedPage can be restored.
   */
  public boolean canBeRestored(DeletedPage deletedPage)
  {
    if (deletedPage == null)
    {
      return false;
    }

    Wiki wiki = deletedPage.getWiki();

    if (wiki == null)
    {
      return false;
    }

    String name = deletedPage.getName();

    return byNameAndWiki(name, wiki) == null;
  }

  /**
   * Inserts the homepage for the given Wiki.
   *
   * @param wiki the Wiki.
   * @return the Wiki homepage.
   */
  public synchronized Page insertHomepage(Wiki wiki)
  {
    // security check
    SecurityService.checkEditWiki(wiki);

    Page page = new Page();

    page.setName(Page.HOMEPAGE_NAME);

    page.setTitle(Message.get("page.homepage.init.title", "en"));

    page.setContent("");

    setCommonAttributes(page);

    page.setWikiId(wiki.getId());

    insert(page);

    return page;
  }

  /**
   * Increments the number of Comments for the given Page.
   *
   * @param page the Page.
   */
  public void incrementNumComment(Page page)
  {
    synchronized (page)
    {
      page.setNumComment(page.getNumComment() + 1);

      persistUpdateOnly(page);
    }
  }

  /**
   * Decrements the number of comments for the given Page.
   *
   * @param page the page.
   */
  public void decrementNumComment(Page page)
  {
    synchronized (page)
    {
      page.setNumComment(page.getNumComment() - 1);

      persistUpdateOnly(page);
    }
  }

  /**
   * Returns the Page having the given name and Wiki.
   *
   * @param name the name.
   * @param wiki the wiki.
   * @return the Page having the given name and Wiki.
   */
  public Page byNameAndWiki(String name, Wiki wiki)
  {
    String[] names = {"name", "wikiId"};
    Object[] values = {name, wiki.getId()};

    return _datastore.firstByAttributes(Page.class, names, values);
  }

  /**
   * Returns the Pages having the given wikiId.
   *
   * @param wikiId the wiki id.
   * @return the Pages having the given wikiId.
   */
  public List<Page> byWiki(long wikiId)
  {
    return _datastore.byAttribute(Page.class, "wikiId", wikiId, "title", 0, Integer.MAX_VALUE);
  }

  /**
   * Returns the last public Pages.
   *
   * @return the last public Pages.
   */
  public List<Page> lastPublic()
  {
    return _datastore.byQuery(Page.class, QUERY_LAST_PUBLIC, null, "-page.created", 0, Constants.PAGE_LAST_PUBLIC_NUM);
  }

  /**
   * Replaces the given previousString with the given newString in all the
   * given Wiki Pages content. This is used mainly to replace URLs.
   *
   * @param wikiId the Wiki id.
   * @param previousString the previous String.
   * @param newString the new String.
   */
  private void replaceContent(long wikiId, String previousString, String newString)
  {
    Collection<Page> pages = byContent(wikiId, previousString);

    previousString = cleanupRegexp(previousString);

    newString = cleanupRegexp(newString);

    for (Page thePage : pages)
    {
      String content = thePage.getContent().replaceAll(previousString, newString);

      thePage.setContent(content);

      persistUpdateOnly(thePage);
    }
  }

  /**
   * Returns the Pages of the given Wiki having the given content.
   *
   * @param wikiId the Wiki id.
   * @param content the content.
   * @return the Pages of the given Wiki having the given content.
   */
  public List<Page> byContent(long wikiId, String content)
  {
    // escaping
    content = content.replaceAll("'", "''");

    StringBuilder query = new StringBuilder();

    query.append("SELECT * FROM page ");
    query.append("WHERE wikiId = ").append(wikiId).append(" ");
    query.append("AND ");
    query.append("MATCH (title, content) AGAINST ('");
    query.append(content);
    query.append("' IN BOOLEAN MODE)");

    return byQuery(query.toString(), null, null, 0, Integer.MAX_VALUE);
  }

  /**
   * Returns the pages corresponding to the given query string and attributes,
   * ordered by the given sort, starting at offset and returning at most
   * limit.
   *
   * @param queryString the query string.
   * @param queryAttributes the query attributes.
   * @param sort the attribute used to order the objects.
   * @param offset the index to start (e.g. 0 to start at the beginning).
   * @param limit the maximum number of objects to return.
   * @return the pages corresponding to the given query string and attributes.
   */
  public List<Page> byQuery(String queryString, String[] queryAttributes, Sort sort, int offset, int limit)
  {
    return _datastore.byQuery(Page.class, queryString, queryAttributes, Sort.toWire(sort), offset, limit);
  }

  /**
   * Returns the number of pages corresponding to the given query string and
   * attributes.
   *
   * @param queryString the query string.
   * @param queryAttributes the query attributes, can be null.
   * @return the number of pages corresponding to the given query string and
   *         attributes.
   */
  public long countByQuery(String queryString, String[] queryAttributes)
  {
    return _datastore.countByQuery(queryString, queryAttributes);
  }

  /**
   * Returns the page having the given id or null if it doesn't exist.
   *
   * @param id the page id.
   * @return the page having the given id or null if it doesn't exist.
   */
  public Page get(long id)
  {
    return _datastore.get(Page.class, id);
  }

  /**
   * Returns the last Page.
   *
   * @return the last Page.
   */
  public Page last()
  {
    return _datastore.last(Page.class);
  }

  /**
   * Checks if the two given pages are similar (e.g.) have the same name,
   * title and content.
   *
   * @param page1 the first page.
   * @param page2 the second page.
   * @return true if the two given page are similar.
   */
  public boolean areSimilar(Page page1, Page page2)
  {
    // we check the content, title and name attribute in order of change probability

    if (!page1.getContent().equals(page2.getContent()))
    {
      return false;
    }

    if (!page1.getTitle().equals(page2.getTitle()))
    {
      return false;
    }

    if (!page1.getName().equals(page2.getName()))
    {
      return false;
    }

    return true;
  }

  /**
   * Formats the given page before updating or inserting it.
   *
   * @param page the page to format.
   */
  protected void format(Page page)
  {
    // name
    String name = Util.clean(page.getName());
    page.setName(name);

    // title
    String title = page.getTitle();
    title = Util.removeScriptTag(title);
    title = Util.clean(title);
    page.setTitle(title);

    // content
    String content = Util.clean(page.getContent());
    page.setContent(content);
  }

  /**
   * Replace the links of the given Wiki, e.g when a
   * File is renamed.
   *
   * @param wikiId the Wiki id.
   * @param directory true if we are changing links of a directory.
   * @param from the form link.
   * @param to the to link.
   */
  public void replaceLinks(long wikiId, boolean directory, String from, String to) throws IOException
  {
    String oldLink;
    String newLink;

    // directory : slash at the end and no double quotes
    if (directory)
    {
      // links : href
      oldLink = "href=\"" + from + "/";
      newLink = "href=\"" + to + "/";

      replaceContent(wikiId, oldLink, newLink);

      // images : src
      oldLink = "src=\"" + from + "/";
      newLink = "src=\"" + to + "/";

      replaceContent(wikiId, oldLink, newLink);
    }
    // files : double quotes at the end
    else
    {
      // links : href
      oldLink = "href=\"" + from + "\"";
      newLink = "href=\"" + to + "\"";

      replaceContent(wikiId, oldLink, newLink);

      // images : src
      oldLink = "src=\"" + from + "\"";
      newLink = "src=\"" + to + "\"";

      replaceContent(wikiId, oldLink, newLink);
    }
  }

  /**
   * Handles the fact that a Page is renamed.
   *
   * @param page the Page.
   * @param lastRevision the last revision of the Page.
   */
  private void handlePageRename(Page page, PageArchive lastRevision)
  {
    try
    {
      // no change
      if (page.getName().equals(lastRevision.getName()))
      {
        return;
      }

      replaceLinks(page.getWikiId(), false, lastRevision.getAbsoluteUrl(), page.getAbsoluteUrl());
    }
    // we don't want to stop if there is a problem
    catch (Exception e)
    {
      _log.error("Error while renaming page #" + page.getId(), e);
    }
  }

  /**
   * Sets the common attributes of the given page.
   *
   * @param page the page.
   */
  private void setCommonAttributes(Page page)
  {
    User user = SecurityService.getUser();

    page.setCreated(new Date());

    page.setUserId(user.getName());
    page.setUserLabel(user.getLabel());
    page.setFootprint(SecurityService.getISecurityContext().getFootprint());
  }

  /**
   * Simply persists the changes done by the system on a page. This is
   * different from <code>update(Page)</code> which saves the changes
   * done by a user. Here there is no security check, etc.
   *
   * @param page the page.
   */
  private void persistUpdateOnly(Page page)
  {
    _datastore.update(page);
  }

  /**
   * Removes the special chars used in a regular expression from the given String.
   *
   * @param regexp the String to clean.
   * @return a new String with the special chars used in a regular expression removed.
   */
  private String cleanupRegexp(String regexp)
  {
    regexp = regexp.replaceAll("\\$", "\\\\\\$");
    regexp = regexp.replaceAll("\\?", "\\\\\\?");
    regexp = regexp.replaceAll("\\.", "\\\\\\.");
    regexp = regexp.replaceAll("\\^", "\\\\\\^");

    return regexp;
  }
}