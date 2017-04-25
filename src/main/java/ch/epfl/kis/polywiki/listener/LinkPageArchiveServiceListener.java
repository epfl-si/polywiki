/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.listener;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.service.*;
import com.appilis.core.service.app.*;

/**
 * LinkPageArchiveServiceListener
 */
public class LinkPageArchiveServiceListener extends BaseBusinessObjectServiceListener
{
  @Override
  public void postInsert(BusinessObjectServiceEvent event)
  {
    sendPageNotification(event);
  }

  @Override
  public void postUpdate(BusinessObjectServiceEvent event)
  {
    sendPageNotification(event);
  }

  @Override
  public void postDelete(BusinessObjectServiceEvent event)
  {
    sendPageNotification(event);
  }

  private void sendPageNotification(BusinessObjectServiceEvent event)
  {
    PageArchive archive = (PageArchive) event.getSource();

    EmailService.sendPageNotification(archive, PageArchive.ACTION.valueOf(archive.getAction()));
  }
}