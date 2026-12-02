/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.file;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.service.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.system.Factory;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * FileCreateDirectoryController
 */

@Controller
@RequestMapping("/private/file/createDirectory.go")
public class FileCreateDirectoryController extends PrivateNoTokenController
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

    // directory name
    String name = _fileService.cleanFileName(getUnsafeParameter("name"));

    String workingPath = _fileService.getWorkingPath(_request);

    String newPath = _fileService.getPath(workingPath, name);

    String mode = getAlphaParameter("mode");

    if (!Check.isEmpty(name))
    {
      _fileService.createDirectory(wiki, newPath);
    }

    return redirect("/private/file/list.go?id=" + wiki.getId() + "&path=" + workingPath + "&mode=" + mode);
  }
}
