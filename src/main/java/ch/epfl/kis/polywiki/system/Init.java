/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.system;

import ch.epfl.kis.polywiki.listener.*;
import ch.epfl.kis.polywiki.mvc.*;
import ch.epfl.kis.polywiki.mvc.account.*;
import ch.epfl.kis.polywiki.mvc.auth.*;
import ch.epfl.kis.polywiki.mvc.comment.*;
import ch.epfl.kis.polywiki.mvc.deletedPage.*;
import ch.epfl.kis.polywiki.mvc.file.*;
import ch.epfl.kis.polywiki.mvc.maskedWiki.*;
import ch.epfl.kis.polywiki.mvc.objectRole.*;
import ch.epfl.kis.polywiki.mvc.objectRole.group.*;
import ch.epfl.kis.polywiki.mvc.page.*;
import ch.epfl.kis.polywiki.mvc.pageArchive.*;
import ch.epfl.kis.polywiki.mvc.subscription.*;
import ch.epfl.kis.polywiki.mvc.wiki.*;
import ch.epfl.kis.polywiki.service.*;
import com.appilis.core.mail.*;
import com.appilis.core.mvc.*;
import com.appilis.core.mvc.app.*;
import com.appilis.core.mvc.controller.*;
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

    // MvcControllers

    // Common
    MvcFilter.add(BaseIndexController.class);
    MvcFilter.add(BaseLocaleController.class);
    MvcFilter.add(BaseLogoutController.class);
    MvcFilter.add(StaticController.class);
    MvcFilter.add(RobotsController.class);

    // Misc
    MvcFilter.add(ContactController.class);
    MvcFilter.add(FailoverController.class);
    MvcFilter.add(PrivateUrlController.class);

    // Auth
    MvcFilter.add(AuthProviderSelectionController.class);
    MvcFilter.add(EntraIdInitiateController.class);
    MvcFilter.add(EduIdInitiateController.class);

    // File
    MvcFilter.add(FileGetController.class);
    MvcFilter.add(FileListController.class);
    MvcFilter.add(FileCopyController.class);
    MvcFilter.add(FileUploadController.class);
    MvcFilter.add(FileMoveController.class);
    MvcFilter.add(FileRenameController.class);
    MvcFilter.add(FileDeleteController.class);
    MvcFilter.add(FileDispatcherController.class);
    MvcFilter.add(FileCreateDirectoryController.class);

    // DeletedPage
    MvcFilter.add(DeletedPageListController.class);
    MvcFilter.add(DeletedPageRestoreController.class);
    MvcFilter.add(DeletedPageViewController.class);

    // Comment
    MvcFilter.add(CommentInsertController.class);
    MvcFilter.add(CommentListController.class);
    MvcFilter.add(CommentDeleteController.class);

    // MaskedWiki
    MvcFilter.add(MaskedWikiInsertController.class);
    MvcFilter.add(MaskedWikiListController.class);
    MvcFilter.add(MaskedWikiDeleteController.class);

    // Page
    MvcFilter.add(PageViewController.class);
    MvcFilter.add(PageCleanController.class);
    MvcFilter.add(PagePrintController.class);
    MvcFilter.add(PageInsertController.class);
    MvcFilter.add(PageUpdateController.class);
    MvcFilter.add(PageDeleteController.class);
    MvcFilter.add(PageSearchController.class);
    MvcFilter.add(PageSearchByUserController.class);
    MvcFilter.add(PageSitemapController.class);
    MvcFilter.add(PageHtmlExportController.class);
    MvcFilter.add(PageRssController.class);

    // Subscription
    MvcFilter.add(SubscriptionSubmitController.class);
    MvcFilter.add(SubscriptionConfirmController.class);
    MvcFilter.add(SubscriptionUnsubscribeController.class);

    // PageArchive
    MvcFilter.add(PageArchiveViewController.class);
    MvcFilter.add(PageArchiveByPageController.class);
    MvcFilter.add(PageArchiveByWikiController.class);
    MvcFilter.add(PageArchiveDiffController.class);
    MvcFilter.add(PageArchiveRevertController.class);

    // Wiki
    MvcFilter.add(WikiMyController.class);
    MvcFilter.add(WikiManageController.class);
    MvcFilter.add(WikiInsertController.class);
    MvcFilter.add(WikiUpdateController.class);
    MvcFilter.add(WikiAdvancedController.class);
    MvcFilter.add(WikiAccessController.class);
    MvcFilter.add(WikiDeleteController.class);
    MvcFilter.add(WikiDirectoryListController.class);
    MvcFilter.add(WikiDirectorySearchController.class);

    // ObjectRole
    MvcFilter.add(ObjectRoleInsertController.class);
    MvcFilter.add(ObjectRoleUpdateController.class);
    MvcFilter.add(ObjectRoleDeleteController.class);
    MvcFilter.add(ObjectRoleListController.class);

    // ObjectRole / Group
    MvcFilter.add(ObjectRoleGroupSelectController.class);
    MvcFilter.add(ObjectRoleGroupSearchController.class);

    // Account
    MvcFilter.add(AccountGroupsController.class);

    // ControllerFilters
    Controller.addFilter(new TemplateControllerFilter());
  }
}