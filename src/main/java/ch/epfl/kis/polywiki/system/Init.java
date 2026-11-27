/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.system;

import ch.epfl.kis.polywiki.listener.*;
import ch.epfl.kis.polywiki.mvc.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mail.*;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import com.appilis.core.system.*;

import java.io.*;
import java.util.*;

/**
 * ApplicationInitializer
 */
public class Init implements Initializer
{
  private static final IMailService _mailService = Factory.get("appilis.factory.mail");

  @Override
  public void initialize(Map<String, String> params)
  {
    // register the Locales
    ApplicationResources.addLocale(Locale.FRENCH, true);
    ApplicationResources.addLocale(Locale.ENGLISH, false);

    // email config
    _mailService.setSmtpHost(Config.get("mail.smtp.host"));

    // check mandatory directories
    File tempDirectory = new File(Config.get("system.temp.path"));

    if (!tempDirectory.exists() || !tempDirectory.canWrite())
    {
      throw new RuntimeException("Temporary directory " + tempDirectory.getAbsolutePath() + " doesn't exist or isn't writable. Please check your property 'system.temp.path' in " + com.appilis.core.system.ApplicationInitializer.PROPERTIES_FILE_NAME);
    }

    // register the listeners
    Factory.get(CommentService.class).addListener(new LinkCommentServiceListener());
    Factory.get(WikiService.class).addListener(new LinkWikiServiceListener());
    Factory.get(PageArchiveService.class).addListener(new LinkPageArchiveServiceListener());

    // register the user managers
    String[] userServicesNames = Config.getStringArray("userService.provider");

    for (String userServicesName : userServicesNames)
    {
      String managerClass = Config.get("userService.provider." + userServicesName + ".class");

      try
      {
        IUserService userService = (IUserService) Class.forName(managerClass).newInstance();

        Factory.get(UserService.class).registerIUserService(userService);
      }
      catch (Exception e)
      {
        throw new RuntimeException(managerClass + " is not a valid ch.epfl.kis.polywiki.service.IUserService", e);
      }
    }

    // MvcControllers: registered from their @Controller annotations when the
    // DispatcherServlet starts (see ch.epfl.kis.polywiki.system.MvcConfig and
    // PolywikiRoutes). The former @ControllerMeta annotations and routes.tsv
    // are gone; the metadata is as code.

    // ControllerFilters
    Controller.addFilter(new TemplateControllerFilter());
  }
}