/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import com.appilis.core.service.*;

import java.util.*;

/**
 * MaskedWikiService
 */
@ServiceMeta
    (
        objectType = "maskedWiki",
        objectClass = MaskedWiki.class
    )
public class MaskedWikiService extends BusinessObjectService
{
  /**
   * Returns the MaskedWiki having the given id.
   *
   * @param id the MaskedWiki id.
   * @return the MaskedWiki having the given id.
   */
  public MaskedWiki get(long id)
  {
    return _datastore.get(MaskedWiki.class, id);
  }

  /**
   * Deletes the given MaskedWiki.
   *
   * @param maskedWiki the MaskedWiki to delete.
   */
  public void delete(MaskedWiki maskedWiki)
  {
    if (maskedWiki == null)
    {
      return;
    }

    _datastore.delete(maskedWiki);
  }

  /**
   * Masks the given wiki for the given user.
   *
   * @param wiki the wiki.
   * @param user the user.
   * @return the corresponding MaskedWiki.
   */
  public MaskedWiki mask(Wiki wiki, User user)
  {
    MaskedWiki maskedWiki = new MaskedWiki();

    // system set attributes
    maskedWiki.setCreated(new Date());
    maskedWiki.setUserId(user.getName());
    maskedWiki.setUserLabel(user.getLabel());
    maskedWiki.setFootprint(SecurityService.getISecurityContext().getFootprint());

    maskedWiki.setWikiId(wiki.getId());
    maskedWiki.setWikiLabel(wiki.getLabel());

    _datastore.insert(maskedWiki);

    return maskedWiki;
  }

  /**
   * Returns the MaskedWikis belonging to the given user.
   *
   * @param user the user.
   * @return the MaskedWikis belonging to the given user.
   */
  public List<MaskedWiki> byUser(User user)
  {
    return _datastore.byAttribute(MaskedWiki.class, "userId", user.getName(), "wikiLabel", 0, Integer.MAX_VALUE);
  }
}