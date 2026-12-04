/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;

/**
 * Let you manage users.
 */
public interface IUserService
{
  /**
   * Returns the User having the given id, or null if it does not exists.
   *
   * @param id the user id.
   * @return the User having the given id, or null if it does not exists.
   */
  public User get(String id);

  /**
   * Returns the name of the IUserService.
   *
   * @return the name of the IUserService.
   */
  public String getName();

  /**
   * Returns the user type of class the IUserService is managing.
   *
   * @return the user type of class the IUserService is managing.
   */
  public Class getUserClass();
}