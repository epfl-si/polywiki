/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.mvc.file;

import ch.epfl.kis.polywiki.system.mvc.controller.*;

import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * FileDispatcherController
 */

@Controller
@RequestMapping("/private/file/dispatcher.go")
public class FileDispatcherController extends PrivateNoTokenController
{
  private static final Map<String, String> _actions = new HashMap<String, String>();

  static
  {
    // note : the copy action is named kopy because
    // in a url &copy= is transformed as copyright
    _actions.put("kopy", "/private/file/copy.go");
    _actions.put("delete", "/private/file/delete.go");
    _actions.put("rename", "/private/file/rename.go");
    _actions.put("move", "/private/file/move.go");
  }

  @Override
  public String securityCheck(Object object) throws Exception
  {
    // no security check here, it's done in the
    // dispatched Controllers
    return null;
  }

  @Override
  public String afterSecurityCheck() throws Exception
  {
    String action = null;

    // the parameter is passed as the clicked button name
    for (String param : _actions.keySet())
    {
      if (!isParamaterNull(param))
      {
        action = param;

        break;
      }
    }

    String url = _actions.get(action);

    if (url == null)
    {
      return page404();
    }

    return redirect(url + "?" + getQueryString());
  }
}
