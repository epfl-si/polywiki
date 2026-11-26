/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model;

import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.*;
import com.appilis.core.model.*;
import ch.epfl.kis.polywiki.system.Factory;
import com.appilis.core.system.*;
import ch.epfl.kis.polywiki.util.*;

import java.util.*;

/**
 * Page.
 */
public class Page extends BusinessObject
{
  /**
   * The reserved name for the homepage.
   */
  public static final String HOMEPAGE_NAME = "index";

  /**
   * The reserved name for the sitemap.
   */
  public static final String SITEMAP_NAME = "sitemap";

  /**
   * The reserved name for documents.
   */
  public static final String DOCUMENTS_NAME = "documents";

  // automatic attributes
  private Date _created;
  private String _userId;
  private String _userLabel;
  private String _footprint;
  private int _numComment;

  @Attribute
      (
          type = BusinessObject.TYPE_TEXT,
          size = 40,
          maxLength = 255
      )
  private String _title;

  @Attribute
      (
          type = BusinessObject.TYPE_BIG_TEXT,
          removeHtmlTags = false
      )
  private String _content;

  @Attribute
      (
          type = BusinessObject.TYPE_TEXT,
          size = 30,
          maxLength = 128
      )
  private String _name;

  @Attribute
      (
          type = BusinessObject.TYPE_INT
      )
  private long _wikiId;

  public String getName()
  {
    return _name;
  }

  public void setName(String name)
  {
    _name = name;
  }

  public String getTitle()
  {
    return _title;
  }

  public void setTitle(String title)
  {
    _title = title;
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

  /**
   * TODO remove this.
   */
  public String getHttpsContent()
  {
    return _content.replace("http://wiki.epfl.ch", "https://wiki.epfl.ch");
  }

  public String getContent()
  {
    return _content;
  }

  public void setContent(String content)
  {
    _content = content;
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

  public Wiki getWiki()
  {
    return Factory.get(WikiService.class).get(_wikiId);
  }

  public int getNumComment()
  {
    return _numComment;
  }

  public void setNumComment(int numComment)
  {
    _numComment = numComment;
  }

  // calculated attributes -----------------------------------------------------

  /**
   * Returns true if the page is the homepage of the wiki.
   *
   * @return true if the page is the homepage of the wiki.
   */
  public boolean isHomepage()
  {
    return HOMEPAGE_NAME.equals(_name);
  }

  /**
   * Returns true if the page has LaTeX in the content.
   *
   * @return true if the page has LaTeX in the content.
   */
  public boolean hasLatex()
  {
    return _content.indexOf(Config.get("latex.delimiter")) != -1;
  }

  /**
   * Returns the page truncated name.
   *
   * @return the page truncated name.
   */
  public String getTruncatedName()
  {
    int length = _name.length();

    if (length < Constants.PAGE_NAME_TRUNCATE_AFTER)
    {
      return _name;
    }

    return _name.substring(0, Constants.PAGE_NAME_TRUNCATE_AFTER) + "...";
  }

  public String getAbsoluteUrl()
  {
    Wiki wiki = getWiki();

    if (Check.isEmpty(wiki.getBaseUrl()))
    {
      if (isHomepage())
      {
        return Constants.SITE_BASE_URL_SECURE + "/" + getWiki().getName();
      }

      return Constants.SITE_BASE_URL_SECURE + "/" + getWiki().getName() + "/" + _name;
    }
    else
    {
      if (isHomepage())
      {
        return "https://" + wiki.getBaseUrl();
      }

      return "https://" + wiki.getBaseUrl() + "/" + _name;
    }
  }
}