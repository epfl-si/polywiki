/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.system;

import ch.epfl.kis.polywiki.system.*;

/**
 * Constants.
 */
public interface Constants
{
  /**
   * The site context path.
   */
  String SITE_CONTEXT_PATH = Config.get("site.contextPath");

  /**
   * The site base url, including the context (if any),
   * without a slash at the end.
   */
  String SITE_HOSTNAME = Config.get("site.hostname");

  /**
   * The encoding used by the FileService.
   */
  String SITE_FILE_SERVICE_ENCODING = Config.get("fileService.encoding");

  /**
   * The site base url, including the context (if any),
   * without a slash at the end.
   */
  String SITE_BASE_URL = "http://" + SITE_HOSTNAME + SITE_CONTEXT_PATH;

  /**
   * The site secure base url, including the context (if any),
   * without a slash at the end.
   */
  String SITE_BASE_URL_SECURE = "https://" + SITE_HOSTNAME + SITE_CONTEXT_PATH;

  /**
   * The regular expressions allowed for Wiki names.
   */
  String WIKI_NAME_REGEXP = "[a-z0-9\\.\\-]*";

  /**
   * The regular expressions allowed for page names.
   */
  String PAGE_NAME_REGEXP = Config.get("page.name.regexp");

  /**
   * The additional chars allowed in a query.
   */
  String QUERY = " '-._@";

  /**
   * The path where the application can store temporary files.
   */
  String SYSTEM_TEMP_PATH = Config.get("system.temp.path");

  /**
   * The number of articles to show for the "last public articles".
   */
  int PAGE_LAST_PUBLIC_NUM = 10;

  /**
   * The maximum number of characters for a page name before
   * it gets truncated in some views.
   */
  int PAGE_NAME_TRUNCATE_AFTER = 20;

  /**
   * The mail account name used to send general emails.
   */
  String MAIL_INFO_NAME = Config.get("mail.account.info.name");

  /**
   * The mail account email used to send general emails.
   */
  String MAIL_INFO_EMAIL = Config.get("mail.account.info.email");

  /**
   * The mail account email used for test cases.
   */
  String MAIL_TEST_EMAIL = Config.get("mail.account.test.email");

  /**
   * The host of the LDAP server.
   */
  String LDAP_HOST = Config.get("ldap.host");

  /**
   * The port of the LDAP server.
   */
  int LDAP_PORT = Config.getInt("ldap.port");

  /**
   * The version of the LDAP server.
   */
  int LDAP_VERSION = Config.getInt("ldap.version");

  /**
   * The username used to connect to the LDAP server.
   */
  String LDAP_USERNAME = Config.get("ldap.username");

  /**
   * The password used to connect to the LDAP server.
   */
  String LDAP_PASSWORD = Config.get("ldap.password");

  /**
   * The organizations used to search the users.
   */
  String[] LDAP_ORGANIZATIONS = Config.getStringArray("ldap.organizations");
}