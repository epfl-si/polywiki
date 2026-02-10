/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model;

import com.appilis.core.model.*;

import java.security.*;
import java.util.*;

/**
 * User.
 */
public abstract class User extends BusinessObject implements Principal
{
  private String _name;
  private String _username;
  private String _email;
  private String _firstName;
  private String _lastName;
  String _label;

  public User(String name)
  {
    _name = name;
  }

  public String getUsername()
  {
    return _username;
  }

  public void setUsername(String username)
  {
    _username = username;
  }

  public String getEmail()
  {
    return _email;
  }

  public void setEmail(String email)
  {
    _email = email;
  }

  public String getFirstName()
  {
    return _firstName;
  }

  public void setFirstName(String firstName)
  {
    _firstName = firstName;
  }

  public String getLastName()
  {
    return _lastName;
  }

  public void setLastName(String lastName)
  {
    _lastName = lastName;
  }

  public String getName()
  {
    return _name;
  }

  /**
   * Returns the external ID of the user (e.g., OIDC "sub" claim).
   * This is an alias for getName() to make the code more explicit.
   *
   * @return the external ID of the user.
   */
  public String getExternalId()
  {
    return _name;
  }

  public String getLabel()
  {
    String ln = getLastName();
    String fn = getFirstName();
    if (ln != null && fn != null) return ln + " " + fn;
    if (ln != null) return ln;
    if (fn != null) return fn;
    return null;
  }

  public void setLabel(String label)
  {
    _label = label;
  }

  /**
   * Returns true if the given user is a guest.
   *
   * @return true if the given user is a guest.
   */
  public abstract boolean isGuest();

  /**
   * Returns the Collection of Groups this user is member of.
   *
   * @return the Collection of Groups this user is member of.
   */
  public abstract List<Group> getGroups();

  @Override
  public boolean equals(Object other)
  {
    if (this == other)
    {
      return true;
    }
    if (!(other instanceof User))
    {
      return false;
    }

    final User user = (User) other;

    if (!_name.equals(user._name))
    {
      return false;
    }

    return true;
  }

  @Override
  public int hashCode()
  {
    return _name.hashCode();
  }

  @Override
  public String toString()
  {
    return "[id = " + getId() + ", username = " + _username + ", class = " + this.getClass().getName() + "]";
  }
}