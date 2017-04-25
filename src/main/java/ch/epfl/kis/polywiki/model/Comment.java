/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model;

import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.model.*;
import com.appilis.core.system.*;

import java.util.*;

/**
 * Comment.
 */
public class Comment extends BusinessObject
{
  private Date _created;
  private String _userId;
  private String _userLabel;
  private String _footprint;
  private long _wikiId;

  @Attribute
      (
          type = BusinessObject.TYPE_BIG_TEXT,
          removeHtmlTags = false
      )
  private String _content;

  @Attribute
      (
          type = BusinessObject.TYPE_INT
      )
  private long _pageId;

  public String getContent()
  {
    return _content;
  }

  public void setContent(String content)
  {
    _content = content;
  }

  public long getWikiId()
  {
    return _wikiId;
  }

  public void setWikiId(long wikiId)
  {
    _wikiId = wikiId;
  }

  public Date getCreated()
  {
    return _created;
  }

  public void setCreated(Date created)
  {
    _created = created;
  }

  public String getUserId()
  {
    return _userId;
  }

  public void setUserId(String userId)
  {
    _userId = userId;
  }

  public String getUserLabel()
  {
    return _userLabel;
  }

  public void setUserLabel(String userLabel)
  {
    _userLabel = userLabel;
  }

  public String getFootprint()
  {
    return _footprint;
  }

  public void setFootprint(String footprint)
  {
    _footprint = footprint;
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
  public Wiki getWiki()
  {
    return Factory.get(WikiService.class).get(_wikiId);
  }

  /**
   * Returns true if the comment has LaTeX in the content.
   *
   * @return true if the comment has LaTeX in the content.
   */
  public boolean hasLatex()
  {
    return _content.indexOf(Config.get("latex.delimiter")) != -1;
  }

  public Page getPage()
  {
    return Factory.get(PageService.class).get(_pageId);
  }

  public String getAbsoluteUrl()
  {
    return getWiki().getAbsoluteUrl() + "/public/comment/list.go?pageId=" + _pageId + "&wikiId=" + _wikiId;
  }
}