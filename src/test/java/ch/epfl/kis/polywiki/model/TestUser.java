/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model;

import java.util.*;

/**
 * TestUser
 */
public class TestUser extends User
{
  public TestUser(String name)
  {
    super(name);
  }

  @Override
  public boolean isGuest()
  {
    return false;
  }

  @Override
  public List<Group> getGroups()
  {
    return null;
  }
}