/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;

import java.util.*;

/**
 * UserService.
 */
public class UserService
{
  private static final Map<Class, IUserService> _userServicesClassMap = new HashMap<>();
  private static final Map<String, IUserService> _userServicesNameMap = new HashMap<>();
  private static final List<IUserService> _userServicesList = new ArrayList<>();


  /**
   * Returns the user having the given id and class (e.g. EntraIdUser.class), or
   * null if the user does not exist.
   *
   * @param id the user id.
   * @param klass the user class.
   * @return the user having the given id and class.
   */
  public User get(String id, Class klass)
  {
    IUserService userService = _userServicesClassMap.get(klass);

    if (userService == null)
    {
      throw new RuntimeException("No IUserService registered for class " + klass.getName());
    }

    return userService.get(id);
  }

  /**
   * Returns the user having the given id, using the IUserService having
   * the given name.
   *
   * @param id the user id.
   * @param name the IUserService name.
   * @return the user having the given id.
   */
  public User get(String id, String name)
  {
    IUserService userService = _userServicesNameMap.get(name);

    if (userService == null)
    {
      throw new RuntimeException("No IUserService registered having the name " + name);
    }

    return userService.get(id);
  }

  /**
   * Returns the user having the given id, using all the registered
   * IUserServices in the order they were registered, or null if the user cannot
   * be found.
   *
   * @param id the user id.
   * @return the user having the given id.
   */
  public User get(String id)
  {
    for (IUserService userService : _userServicesList)
    {
      User user = userService.get(id);

      if (user != null)
      {
        return user;
      }
    }

    return null;
  }

  /**
   * Authenticates a user by finding one with the given username and password,
   * and returns it. If the username does not exist or the password is false,
   * returns null.
   *
   * @param username the username.
   * @param password the password.
   * @return the User, or null if it does not exist.
   */
  public User authenticate(String username, String password)
  {
    for (int i = 0; i < _userServicesList.size(); i++)
    {
      IUserService userService = _userServicesList.get(i);

      return userService.authenticate(username, password);
    }

    return null;
  }

  /**
   * Registers the given IUserService. The order importer which the IUserServices are
   * registered is important.
   *
   * @param userService the IUserService to register.
   */
  public void registerIUserService(IUserService userService)
  {
    _userServicesClassMap.put(userService.getUserClass(), userService);
    _userServicesNameMap.put(userService.getName(), userService);
    _userServicesList.add(userService);
  }
}