/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model;

import java.util.*;

/**
 * Lock.
 */
public class Lock
{
  private int _id;
  private Date _date;
  private Page _page;
  private User _user;
  private Map<String, Locale> _watchingEmails = new Hashtable<String, Locale>();

  public int getId()
  {
    return _id;
  }

  public void setId(int id)
  {
    _id = id;
  }

  public Date getDate()
  {
    return _date;
  }

  public void setDate(Date date)
  {
    _date = date;
  }

  public Page getPage()
  {
    return _page;
  }

  public void setPage(Page page)
  {
    _page = page;
  }

  public User getUser()
  {
    return _user;
  }

  public void setUser(User user)
  {
    _user = user;
  }

  public Map<String, Locale> getWatchingEmails()
  {
    return _watchingEmails;
  }

  public void addWatcher(String email, Locale locale)
  {
    _watchingEmails.put(email, locale);
  }

  public boolean equals(Object o)
  {
    if (this == o)
    {
      return true;
    }
    if (o == null || getClass() != o.getClass())
    {
      return false;
    }

    final Lock lock = (Lock) o;

    if (_id != lock._id)
    {
      return false;
    }

    return true;
  }

  public int hashCode()
  {
    return _id;
  }
}