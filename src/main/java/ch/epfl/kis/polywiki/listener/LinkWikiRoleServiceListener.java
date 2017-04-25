/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.listener;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.role.*;
import com.appilis.core.service.*;
import com.appilis.core.service.app.*;
import com.appilis.core.system.*;

/**
 * LinkWikiRoleServiceListener
 */
public class LinkWikiRoleServiceListener extends BaseBusinessObjectServiceListener
{
  private static final WikiService _wikiService = Factory.get(WikiService.class);
  private static final IFileService _fileService = Factory.get("fileService.class");

  public void postInsert(BusinessObjectServiceEvent event)
  {
    updateAcls(event);
  }

  public void postUpdate(BusinessObjectServiceEvent event)
  {
    updateAcls(event);
  }

  public void postDelete(BusinessObjectServiceEvent event)
  {
    updateAcls(event);
  }

  private void updateAcls(BusinessObjectServiceEvent event)
  {
  }
}