/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.datastore.Sort;
import ch.epfl.kis.polywiki.model.*;
import com.appilis.core.service.*;
import org.apache.commons.beanutils.*;

import java.util.*;

/**
 * DeletedPageService
 */
public class DeletedPageService extends BusinessObjectService
{
  /**
   * Returns the DeletedPage having the given id.
   *
   * @param id the id.
   * @return the DeletedPage having the given id.
   */
  public DeletedPage get(long id)
  {
    return _datastore.get(DeletedPage.class, id);
  }

  /**
   * Handles the deletion of the given page.
   *
   * @param page the page.
   */
  public void handleDeletion(Page page)
  {
    try
    {
      DeletedPage deleted = new DeletedPage();

      BeanUtils.copyProperties(deleted, page);

      // sets the correct ids
      deleted.setId(0);
      deleted.setPageId(page.getId());

      _datastore.insert(deleted);
    }
    catch (Exception e)
    {
      throw new RuntimeException(e);
    }
  }

  /**
   * Returns the DeletedPage for the given page id.
   *
   * @param pageId the page id.
   * @return the DeletedPage for the given page id.
   */
  public DeletedPage byPageId(long pageId)
  {
    return _datastore.firstByAttribute(DeletedPage.class, "pageId", pageId);
  }

  /**
   * Returns the DeletedPages for the given wikiId.
   *
   * @param wikiId the wikiId.
   * @param sort the sort attribute, can be null.
   * @param offset the query offset, starts at 0.
   * @param limit the number of objects to return.
   * @return the DeletedPages for the given wikiId.
   */
  public List<DeletedPage> byWiki(long wikiId, Sort sort, int offset, int limit)
  {
    return _datastore.byAttribute(DeletedPage.class, "wikiId", wikiId, Sort.toWire(sort), offset, limit);
  }

  /**
   * Returns the number of DeletedPages for the given wikiId.
   *
   * @param wikiId the wikiId.
   * @return the number of DeletedPages for the given wikiId.
   */
  public long countByWiki(long wikiId)
  {
    return _datastore.countByAttribute(DeletedPage.class, "wikiId", wikiId);
  }

  /**
   * Deletes the given DeletedPage (because it's restored).
   *
   * @param deletedPage the DeletedPage.
   */
  public void delete(DeletedPage deletedPage)
  {
    _datastore.delete(deletedPage);
  }
}