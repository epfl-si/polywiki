/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model;

import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.model.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;

import java.util.*;

/**
 * Subscription.
 */
public class Subscription extends BusinessObject
{
  public static final int TYPE_ID_WIKI = 1;

  public static final int TYPE_ID_PAGE = 2;

  private Date _created;
  private String _footprint;
  private String _code;
  private boolean _confirmed;

  @Attribute
      (
          type = BusinessObject.TYPE_INT_ENUM,
          intEnumKey = "subscription.typeId.label"
      )
  private int _typeId;

  @Attribute
      (
          type = BusinessObject.TYPE_EMAIL
      )
  private String _email;

  @Attribute
      (
          type = BusinessObject.TYPE_INT
      )
  private long _wikiId;

  @Attribute
      (
          type = BusinessObject.TYPE_INT
      )
  private long _pageId;

  @Attribute
      (
          type = BusinessObject.TYPE_BOOLEAN,
          required = false
      )
  private boolean _comments;

  public int getTypeId()
  {
    return _typeId;
  }

  public void setTypeId(int typeId)
  {
    _typeId = typeId;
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

  public String getEmail()
  {
    return _email;
  }

  public void setEmail(String email)
  {
    _email = email;
  }

  public String getCode()
  {
    return _code;
  }

  public void setCode(String code)
  {
    _code = code;
  }

  public boolean getConfirmed()
  {
    return _confirmed;
  }

  public void setConfirmed(boolean confirmed)
  {
    _confirmed = confirmed;
  }

  public boolean getComments()
  {
    return _comments;
  }

  public void setComments(boolean comments)
  {
    _comments = comments;
  }

  // calculated attributes ----------------------------------------------------
  public Wiki getWiki()
  {
    return Factory.get(WikiService.class).get(_wikiId);
  }
}
