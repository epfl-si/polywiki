/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.listener;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.role.IObjectRoleService;
import ch.epfl.kis.polywiki.role.ObjectRole;
import ch.epfl.kis.polywiki.role.impl.datastore.DatastoreObjectRoleService;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;

import java.io.*;
import java.util.*;

/**
 * Listeners for the WikiService regarding the objects directly linked to it.
 */
public class LinkWikiServiceListener extends BaseBusinessObjectServiceListener
{
  private static final PageService _pageService = Factory.get(PageService.class);
  private static final SubscriptionService _subscriptionService = Factory.get(SubscriptionService.class);
  private static final IFileService _fileService = Factory.get("fileService.class");
  private static final IObjectRoleService _objectRoleService = Factory.get(DatastoreObjectRoleService.class);

  @Override
  public void postInsert(BusinessObjectServiceEvent event)
  {
    // when a Wiki is inserted...
    Wiki wiki = (Wiki) event.getSource();

    try
    {
      // we create it's root directory
      _fileService.createRoot(wiki);
    }
    catch (IOException e)
    {
      throw new RuntimeException(e);
    }

    // we add the administrator role to the current Principal
    User user = SecurityService.getUser();

    _objectRoleService.addRole(SecurityService.ROLE_ADMINISTRATOR, user, user.getLabel(), wiki);

    // we create it's homepage
    _pageService.insertHomepage(wiki);
  }

  @Override
  public void preDelete(BusinessObjectServiceEvent event)
  {
    // when a wiki is deleted..
    Wiki wiki = (Wiki) event.getSource();

    // we delete all it's objectRoles
    Collection objectRoles = _objectRoleService.byBusinessObject(wiki);

    for (Object role : objectRoles)
    {
      ObjectRole objectRole = (ObjectRole) role;

      _objectRoleService.delete(objectRole);
    }

    // todo delete all the Comments

    // todo delete all the MaskedWikis

    _subscriptionService.deleteByWiki(wiki);

    try
    {
      // we delete it's root directory
      _fileService.deleteRoot(wiki);
    }
    catch (IOException e)
    {
      throw new RuntimeException(e);
    }
  }
}