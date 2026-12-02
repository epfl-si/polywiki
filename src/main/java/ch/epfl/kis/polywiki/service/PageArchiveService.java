/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.model.*;
import com.appilis.core.service.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;

import java.util.*;

/**
 * PageArchiveService
 */
@ServiceMeta
    (
        objectType = "pageArchive",
        objectClass = PageArchive.class
    )
public class PageArchiveService extends BusinessObjectService
{
  private static final PageService _pageService = Factory.get(PageService.class);

  /**
   * Returns the PageArchive having the given id or null if it doesn't exist.
   *
   * @param id the PageArchive id.
   * @return the PageArchive having the given id or null if it doesn't exist.
   */
  public PageArchive get(long id)
  {
    return _datastore.get(PageArchive.class, id);
  }

  /**
   * Archives the given page.
   *
   * @param page the page to archive.
   * @param action the corresponding PageArchive.ACTION.
   */
  public void archive(Page page, PageArchive.ACTION action)
  {
    PageArchive archive = new PageArchive();

    PageArchive lastRevision = null;

    if (!action.equals(PageArchive.ACTION.insert))
    {
      lastRevision = getLastRevision(page);
    }

    // if we update and the versions are similar, we don't archive
    if (lastRevision != null && action.equals(PageArchive.ACTION.update))
    {
      if (_pageService.areSimilar(lastRevision, page))
      {
        return;
      }
    }

    if (lastRevision == null)
    {
      archive.setVersion(1);
    }
    else
    {
      // save the previous id for performance reasons
      archive.setPreviousId(lastRevision.getId());

      archive.setVersion(lastRevision.getVersion() + 1);
    }

    archive.setContent(page.getContent());
    archive.setCreated(page.getCreated());
    archive.setUserId(page.getUserId());
    archive.setUserLabel(page.getUserLabel());
    archive.setFootprint(page.getFootprint());
    archive.setName(page.getName());
    archive.setPageId(page.getId());
    archive.setTitle(page.getTitle());
    archive.setWikiId(page.getWikiId());
    archive.setAction(action.toString());

    _datastore.insert(archive);

    switch (action)
    {
    case delete:
    {
      postDelete(archive);

      break;
    }
    case insert:
    {
      postInsert(archive);

      break;
    }
    case revert:
    {
      postUpdate(archive);

      break;
    }
    case update:
    {
      postUpdate(archive);

      break;
    }
    case restore:
    {
      postInsert(archive);

      break;
    }
    }
  }

  /**
   * Returns the PageArchives for the given page.
   *
   * @param pageId the Page id.
   * @param sort the attribute used to order the objects.
   * @param offset the index to start (e.g. 0 to start at the beginning).
   * @param limit the maximum number of objects to return.
   * @return the PageArchive having the given page id.
   */
  public List<PageArchive> byPage(long pageId, Sort sort, int offset, int limit)
  {
    return _datastore.byAttribute(PageArchive.class, "pageId", pageId, Sort.toWire(sort), offset, limit);
  }

  /**
   * Returns the number of PageArchives for the given Page.
   *
   * @param pageId the Page id.
   * @return the number of PageArchives for the given Page.
   */
  public long countByPage(long pageId)
  {
    return _datastore.countByAttribute(PageArchive.class, "pageId", pageId);
  }

  /**
   * Returns the PageArchives for the given Wiki.
   *
   * @param wikiId the Wiki id.
   * @param sort the attribute used to order the objects.
   * @param offset the index to start (e.g. 0 to start at the beginning).
   * @param limit the maximum number of objects to return.
   * @return the PageArchives for the given Wiki.
   */
  public List<PageArchive> byWiki(long wikiId, Sort sort, int offset, int limit)
  {
    return _datastore.byAttribute(PageArchive.class, "wikiId", wikiId, Sort.toWire(sort), offset, limit);
  }

  /**
   * Returns the PageArchives for the given Wikis.
   *
   * @param wikis the Wikis.
   * @param sort the attribute used to order the objects.
   * @param offset the index to start (e.g. 0 to start at the beginning).
   * @param limit the maximum number of objects to return.
   * @return the PageArchives for the given Wikis.
   */
  public List<PageArchive> byWikis(Collection<Wiki> wikis, Sort sort, int offset, int limit)
  {
    if (wikis == null || wikis.isEmpty())
    {
      return Collections.EMPTY_LIST;
    }

    StringBuilder query = new StringBuilder("SELECT * FROM pageArchive WHERE wikiId IN (");

    for (Wiki wiki : wikis)
    {
      query.append(wiki.getId()).append(",");
    }

    query.deleteCharAt(query.length() - 1);

    query.append(")");

    return _datastore.byQuery(PageArchive.class, query.toString(), null, Sort.toWire(sort), offset, limit);
  }

  /**
   * Returns the number of PageArchives for the given Wikis.
   *
   * @param wikis the Wikis.
   * @return the number of PageArchives for the given Wikis.
   */
  public long countByWikis(Collection<Wiki> wikis)
  {
    if (wikis == null || wikis.isEmpty())
    {
      return 0;
    }

    StringBuilder query = new StringBuilder("SELECT COUNT(*) FROM pageArchive WHERE wikiId IN (");

    for (Wiki wiki : wikis)
    {
      query.append(wiki.getId()).append(",");
    }

    query.deleteCharAt(query.length() - 1);

    query.append(")");

    return _datastore.countByQuery(query.toString(), null);
  }

  /**
   * Returns the number of PageArchives for the given Wiki.
   *
   * @param wikiId the Wiki id.
   * @return the number of PageArchives for the given Wiki.
   */
  public long countByWiki(long wikiId)
  {
    return _datastore.countByAttribute(PageArchive.class, "wikiId", wikiId);
  }

  /**
   * Returns the last revision of the given Page.
   *
   * @param page the page.
   * @return the last revision of the given Page.
   */
  public PageArchive getLastRevision(Page page)
  {
    Collection result = _datastore.byAttribute(PageArchive.class, "pageId", page.getId(), Sort.desc("id").toWire(), 0, 1);

    if (result.isEmpty())
    {
      return null;
    }

    return (PageArchive) result.iterator().next();
  }

  /**
   * Returns the last PageArchives for the given wiki id.
   *
   * @param wikiId the wiki id.
   * @param num the number of PageArchive to retrieve.
   * @return the last PageArchives for the given wiki id.
   */
  public List<PageArchive> lastByWikiId(long wikiId, int num)
  {
    return _datastore.byAttribute(PageArchive.class, "wikiId", wikiId, Sort.desc("id").toWire(), 0, num);
  }

  /**
   * Returns the last PageArchives for the given page id.
   *
   * @param pageId the page id.
   * @param num the number of PageArchive to retrieve.
   * @return the last PageArchives for the given page id.
   */
  public List<PageArchive> lastByPageId(long pageId, int num)
  {
    return _datastore.byAttribute(PageArchive.class, "pageId", pageId, Sort.desc("id").toWire(), 0, num);
  }
}