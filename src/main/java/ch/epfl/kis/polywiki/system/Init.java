/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.system;

import java.io.File;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

import ch.epfl.kis.polywiki.listener.*;
import ch.epfl.kis.polywiki.mvc.*;
import ch.epfl.kis.polywiki.service.*;

import ch.epfl.kis.polywiki.mail.*;

import ch.epfl.kis.polywiki.system.mvc.controller.*;

/**
 * ApplicationInitializer
 *
 * Phase 6 of the Appilis ejection: the bootstrap runs on the polywiki
 * Config / ApplicationResources / Factory. Phase 9: the last jar bridges
 * are gone - the properties live only in the polywiki ApplicationResources,
 * and the initializer class is resolved against the polywiki Initializer.
 * The properties file and key names keep their "appilis.*" names per the
 * ejection decision (historical continuity, message keys likewise).
 */
public class Init implements Initializer
{
  @Override
  public void initialize(Map<String, String> params)
  {
    bootstrapProperties();

    // register the Locales
    ApplicationResources.addLocale(Locale.FRENCH, true);
    ApplicationResources.addLocale(Locale.ENGLISH, false);

    // email config
    IMailService mailService = Factory.get("appilis.factory.mail");
    mailService.setSmtpHost(Config.get("mail.smtp.host"));

    // check mandatory directories
    File tempDirectory = new File(Config.get("system.temp.path"));

    if (!tempDirectory.exists() || !tempDirectory.canWrite())
    {
      throw new RuntimeException("Temporary directory " + tempDirectory.getAbsolutePath() + " doesn't exist or isn't writable. Please check your property 'system.temp.path' in " + ApplicationInitializer.PROPERTIES_FILE_NAME);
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

  /**
   * The webapp bootstraps through {@link ApplicationInitializer}, which
   * publishes the properties to the polywiki registry; the tests bootstrap
   * through the jar ApplicationInitializer, which only knows the jar
   * registry - so the polywiki one is filled here when needed.
   */
  private static void bootstrapProperties()
  {
    if (ApplicationResources.isInitialized())
    {
      return;
    }

    try
    {
      Properties properties = new Properties();
      properties.load(Init.class.getResourceAsStream("/" + ApplicationInitializer.PROPERTIES_FILE_NAME));
      ApplicationResources.setProperties(properties);
    }
    catch (Exception e)
    {
      throw new RuntimeException(e);
    }
  }
}
