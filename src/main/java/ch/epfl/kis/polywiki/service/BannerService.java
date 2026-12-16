/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.service;

import java.util.Date;

import ch.epfl.kis.polywiki.model.Banner;

/**
 * BannerService lets you find the banner to display: of the banners matching
 * the current time (after their start, before their end), the one with the
 * highest id. There is no back-office form yet — rows are inserted through
 * SQL.
 */
@ServiceMeta
    (
        objectType = "banner",
        objectClass = Banner.class
    )
public class BannerService extends BusinessObjectService
{
  /**
   * Returns the banner to display now, or null: the one matching the
   * current time with the highest id, so the most recently inserted of
   * several concurrent banners wins.
   */
  public Banner current()
  {
    Date now = new Date();

    String query = "SELECT * FROM banner WHERE `start` <= ? AND `end` > ? ORDER BY id DESC";

    return _datastore.firstByQuery(Banner.class, query, new Object[]{now, now});
  }
}
