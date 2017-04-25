/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model;

import com.appilis.core.model.*;

import java.util.*;

/**
 * MaskedWiki.
 */
public class MaskedWiki extends BusinessObject
{
  private Date _created;
  private String _userId;
  private String _userLabel;
  private String _footprint;
  private long _wikiId;
  private String _wikiLabel;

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

  public long getWikiId()
  {
    return _wikiId;
  }

  public void setWikiId(long wikiId)
  {
    _wikiId = wikiId;
  }

  public String getWikiLabel()
  {
    return _wikiLabel;
  }

  public void setWikiLabel(String wikiLabel)
  {
    _wikiLabel = wikiLabel;
  }
}