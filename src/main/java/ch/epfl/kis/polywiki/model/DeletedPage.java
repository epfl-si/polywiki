/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model;

/**
 * DeletedPage
 */
public class DeletedPage extends Page
{
  private long _pageId;

  public long getPageId()
  {
    return _pageId;
  }

  public void setPageId(long pageId)
  {
    _pageId = pageId;
  }
}