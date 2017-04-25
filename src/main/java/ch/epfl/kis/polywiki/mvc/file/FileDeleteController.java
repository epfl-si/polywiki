/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.file;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mvc.controller.*;
import com.appilis.core.system.*;

/**
 * FileDeleteController
 */
@ControllerMeta
    (
        path = "/private/file/delete.go"
    )
public class FileDeleteController extends PrivateNoTokenController
{
  private static final IFileService _fileService = Factory.get("fileService.class");

  @Override
  public String securityCheck(Object object) throws Exception
  {
    return SecurityService.controllerCanEditWiki(this, getIdParameter());
  }

  @Override
  public String afterSecurityCheck() throws Exception
  {
    Wiki wiki = (Wiki) getAttribute("wiki");

    String workingPath = _fileService.getWorkingPath(_request);

    String[] selectedPaths = _fileService.getSelectedPaths(_request);

    if (selectedPaths != null)
    {
      for (String path : selectedPaths)
      {
        _fileService.delete(wiki, path);
      }
    }

    return redirect("/private/file/list.go?id=" + wiki.getId() + "&path=" + workingPath);
  }
}