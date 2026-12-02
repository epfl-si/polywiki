/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model;

import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import org.apache.commons.beanutils.*;

/**
 * PageArchive.
 */
public class PageArchive extends Page
{
  public enum ACTION
  {
    insert, update, revert, delete, restore
  }

  private int _version;
  private String _action;
  private long _previousId;
  private long _pageId;

  public int getVersion()
  {
    return _version;
  }

  public void setVersion(int version)
  {
    _version = version;
  }

  public String getAction()
  {
    return _action;
  }

  public void setAction(String action)
  {
    _action = action;
  }

  public long getPreviousId()
  {
    return _previousId;
  }

  public void setPreviousId(long previousId)
  {
    _previousId = previousId;
  }

  public long getPageId()
  {
    return _pageId;
  }

  public void setPageId(long pageId)
  {
    _pageId = pageId;
  }

  // calculated attributes -----------------------------------------------------

  /**
   * Returns the original Page this PageArchive relates to.
   *
   * @return the original Page this PageArchive relates to.
   */
  public Page getOriginalPage()
  {
    Page page = Factory.get(PageService.class).get(_pageId);

    if (page != null)
    {
      return page;
    }

    // the page has been deleted, we retrieve it
    DeletedPage deleted = Factory.get(DeletedPageService.class).byPageId(_pageId);

    page = new Page();

    try
    {
      BeanUtils.copyProperties(page, deleted);

      // sets the correct id
      page.setId(deleted.getPageId());

      return page;
    }
    catch (Exception e)
    {
      throw new RuntimeException(e);
    }
  }

}