/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.model.*;
import ch.epfl.kis.polywiki.util.Formatter;
import ch.epfl.kis.polywiki.system.mvc.controller.*;
import ch.epfl.kis.polywiki.role.ObjectRole;
import ch.epfl.kis.polywiki.system.*;
import ch.epfl.kis.polywiki.util.*;
import org.apache.commons.lang3.*;

import jakarta.servlet.http.*;
import jakarta.servlet.jsp.*;
import java.io.*;
import java.util.*;

/**
 * WebViewService
 */
public class WebViewService
{
  /**
   * The request attribute used to store the language selection, if any.
   */
  public static final String ATTRIBUTE_LANGUAGE_SELECTION = "languageSelection";

  /**
   * Private constructor, use static methods instead.
   */
  private WebViewService()
  {
  }

  public static String getWikiUpdatesRssTitle(Wiki wiki, Locale locale)
  {
    return StringEscapeUtils.escapeXml10(Message.format("page.observer.wiki.title", locale, wiki.getLabel()));
  }

  public static String getWikiUpdatesRssDescription(Wiki wiki, Locale locale)
  {
    return StringEscapeUtils.escapeXml10(Message.format("page.observer.wiki.description", locale, wiki.getLabel()));
  }

  public static String getPageUpdatesRssTitle(Page page, Locale locale)
  {
    return StringEscapeUtils.escapeXml10(Message.format("page.observer.page.title", locale, page.getTitle()));
  }

  public static String getPageUpdatesRssDescription(Page page, Locale locale)
  {
    return StringEscapeUtils.escapeXml10(Message.format("page.observer.page.description", locale, page.getTitle()));
  }

  /**
   * Returns the role with a directory link, if any.
   *
   * @param context the PageContext.
   * @return the role with a directory link, if any.
   */
  public static String linkedRole(PageContext context, String attribute)
  {
    ObjectRole role = (ObjectRole) context.findAttribute(attribute);

    if (role == null)
    {
      return "";
    }

    String link = null;
    String principal = role.getPrincipalName();

    if (role.getPrincipalClassName().equals(EntraIdUser.class.getName()))
    {
      link = "https://people.epfl.ch/cgi-bin/people?id=" + principal;
    }
    else
    {
      if (principal.startsWith("U"))
      {
        link = "https://search.epfl.ch/search/ubrowse.action?acro=" + principal.substring(1);
      }
    }

    if (link != null)
    {
      return "<a href=\"" + link + "\" target=\"blank\">" + role.getPrincipalLabelEncoded() + "</a>";
    }

    return role.getPrincipalLabelEncoded();
  }

  /**
   * Prints the header menu.
   *
   * @param context the context
   * @throws IOException on IO error.
   */
  public static void printHeaderMenu(PageContext context) throws IOException
  {
    JspWriter out = context.getOut();
    HttpServletRequest request = (HttpServletRequest) context.getRequest();
    Locale locale = Controller.getLocale(context);

    Page page = (Page) request.getAttribute("page");

    if (page != null)
    {
      out.print("<a target=\"_blank\" href=\"" + UrlService.getPagePrintUrl(page, UrlService.RELATIVE_CONTEXT_PATH) + "\">");
      out.print(Message.get("common.print", locale));
      out.print("</a> | ");
    }

    User user = SecurityService.getUserIfAny();

    if (user == null)
    {
      out.print("<a href=\"" + UrlService.getLoginUrl(UrlService.RELATIVE_CONTEXT_PATH) + "\">" + Message.get("common.login", locale) + "</a>");
    }
    else
    {
      // Get display name: label (Nom Prénom) first, then fallback chain
      String label = user.getLabel();
      String displayName;
      if (label != null && !label.trim().isEmpty() && !label.equals(" "))
      {
        displayName = label;
      }
      else
      {
        displayName = user.getUsername();
        if (displayName == null || displayName.trim().isEmpty())
        {
          displayName = user.getName();
        }
      }
      out.print("<a href=\"" + UrlService.getLogoutUrl(UrlService.RELATIVE_CONTEXT_PATH) + "\">" + Message.get("common.logout", locale) + " (" + displayName + ")</a>");
    }
  }

  /**
   * Returns the page title.
   *
   * @param context the page context.
   * @return the page title.
   */
  public static String getPageTitle(PageContext context)
  {
    HttpServletRequest request = (HttpServletRequest) context.getRequest();

    Page page = (Page) context.findAttribute("page");
    Wiki wiki = (Wiki) context.findAttribute("wiki");

    Locale locale = Controller.getLocale(request);

    if (page != null)
    {
      // no wiki, a common page: the page title stands in for the wiki label
      if (page.isHomepage() && wiki != null)
      {
        return StringEscapeUtils.escapeHtml4(wiki.getLabel());
      }

      return StringEscapeUtils.escapeHtml4(page.getTitle());
    }

    String pageTitle = (String) context.findAttribute(Controller.ATTRIBUTE_PAGE_TITLE);

    if (pageTitle != null)
    {
      String result = Message.get(pageTitle, locale);

      return JspUtil.parseEl(context, result);
    }

    if (wiki != null)
    {
      return wiki.getLabel();
    }

    return Message.get("site.homepage.label", locale);
  }

  /**
   * Returns the navbar, using &lt;ul&gt; as separators.
   *
   * @param pageContext the pageContext.
   * @return the navbar.
   * @throws IOException on IO error.
   */
  public static String getNavbar(PageContext pageContext) throws IOException
  {
    StringBuilder result = new StringBuilder();

    HttpServletRequest request = (HttpServletRequest) pageContext.getRequest();

    Locale locale = Controller.getLocale(request);

    result.append("<ul id=\"breadcrumbs\">\n");

    result.append("  <li><a href=\"").append(Message.get("site.rootPage.url", locale)).append("\">").append(Message.get("site.rootPage.label", locale)).append("</a></li>\n");

    // homepage
    if ("/".equals(request.getRequestURI()))
    {
      result.append("  <li class=\"last\">").append(Message.get("site.homepage.label", locale)).append("</li>\n");
    }
    else
    {
      result.append("  <li><a href=\"").append(Message.get("site.homepage.url", locale)).append("\">").append(Message.get("site.homepage.label", locale)).append("</a></li>\n");
    }

    // navigation defined in the controller
    String[] navigation = (String[]) request.getAttribute(Controller.ATTRIBUTE_NAVIGATION);

    if (navigation != null)
    {
      for (String item : navigation)
      {
        String label = item;
        String url = null;

        int separator = label.indexOf(':');

        if (separator != -1)
        {
          url = label.substring(separator + 1);

          label = label.substring(0, separator);
        }

        label = Message.get(label, locale);
        label = JspUtil.parseEl(pageContext, label);
        label = StringEscapeUtils.escapeHtml4(label);

        if (url != null)
        {
          url = request.getContextPath() + JspUtil.parseEl(pageContext, url);
        }

        if (url == null)
        {
          result.append("  <li class=\"last\">");
          result.append(label);
          result.append("  </li>\n");
        }
        else
        {
          result.append("  <li>");
          result.append("<a href=\"").append(url).append("\">");
          result.append(label);
          result.append("  </a></li>\n");
        }
      }
    }
    else
    {
      Wiki wiki = (Wiki) pageContext.findAttribute("wiki");
      Page page = (Page) pageContext.findAttribute("page");

      if (wiki != null)
      {
        result.append("  <li><a href=\"").append(wiki.getAbsoluteUrl()).append("\">").append(wiki.getLabel()).append("</a></li>\n");
      }

      if (page != null)
      {
        result.append("  <li class=\"last\">").append(StringEscapeUtils.escapeHtml4(page.getTitle())).append("</li>\n");
      }
    }

    result.append("</ul>");

    return result.toString();
  }

  /**
   * Returns the language selection.
   *
   * @param context the context
   * @return the language selection.
   * @throws IOException on IO error.
   */
  public static String getLanguagesSelectionWithUl(PageContext context) throws IOException
  {
    HttpServletRequest request = (HttpServletRequest) context.getRequest();

    // the user cannot change the language for a POST, because some parameters are missing in the url
    if ("POST".equals(request.getMethod()))
    {
      return "";
    }

    StringBuilder result = new StringBuilder();

    // the language selection can be ovveriden by PageViewAction
    String languageSelection = (String) request.getAttribute(ATTRIBUTE_LANGUAGE_SELECTION);

    if (!Check.isEmpty(languageSelection))
    {
      result.append(languageSelection);

      return result.toString();
    }

    Locale locale = Controller.getLocale(request);

    result.append("<ul id=\"languages\" title=\"").append(Message.get("common.language", locale)).append("\">");

    if ("fr".equals(locale.toString()))
    {
      result.append("<li class=\"current\">fran&ccedil;ais</li>");
    }
    else
    {
      result.append("<li><a href=\"").append(request.getContextPath()).append("/noindex/locale.go?locale=fr\" rel=\"nofollow\">fran&ccedil;ais</a></li>");
    }

    if ("en".equals(locale.toString()))
    {
      result.append("<li class=\"current\">English</li>");
    }
    else
    {
      result.append("<li><a href=\"").append(request.getContextPath()).append("/noindex/locale.go?locale=en\" rel=\"nofollow\">English</a></li>");
    }

    result.append("</ul>");

    return result.toString();
  }

  /**
   * Prints the language selection.
   *
   * @param context the context
   * @throws IOException on IO error.
   */
  public static void printLanguageSelection(PageContext context) throws IOException
  {
    JspWriter out = context.getOut();

    HttpServletRequest request = (HttpServletRequest) context.getRequest();

    // the user cannot change the language for a POST, because some parameters are missing in the url
    if ("POST".equals(request.getMethod()))
    {
      return;
    }

    // the language selection can be ovveriden by PageViewAction
    String languageSelection = (String) request.getAttribute(ATTRIBUTE_LANGUAGE_SELECTION);

    if (!Check.isEmpty(languageSelection))
    {
      out.print(languageSelection);
      return;
    }

    Locale locale = Controller.getLocale(request);

    if ("fr".equals(locale.toString()))
    {
      out.print("fran&ccedil;ais");
    }
    else
    {
      out.print("<a href=\"" + request.getContextPath() + "/noindex/locale.go?locale=fr\" rel=\"nofollow\">fran&ccedil;ais</a>");
    }

    out.print(" | ");

    if ("en".equals(locale.toString()))
    {
      out.print("english");
    }
    else
    {
      out.print("<a href=\"" + request.getContextPath() + "/noindex/locale.go?locale=en\" rel=\"nofollow\">english</a>");
    }
  }

  /**
   * Returns the PageArchive modification title.
   *
   * @param archive the PageArchive.
   * @param level the level.
   * @param locale the locale.
   * @return the PageArchive modification title.
   */
  public static String getPageArchiveModificationTitle(PageArchive archive, int level, Locale locale)
  {
    if (level == 1)
    {
      return StringEscapeUtils.escapeXml10(Message.format("page.observer." + level + "." + archive.getAction(), locale, archive.getUserLabel()));
    }
    else
    {
      return StringEscapeUtils.escapeXml10(Message.format("page.observer." + level + "." + archive.getAction(), locale, archive.getTitle(), archive.getUserLabel()));
    }
  }

  /**
   * Prints the given comment content.
   *
   * @param comment the comment.
   * @param index the index.
   * @param context the PageContext.
   * @throws IOException on IO error.
   */
  public static void printComment(Comment comment, PageContext context, int index) throws IOException
  {
    JspWriter out = context.getOut();

    out.print("<div class=\"comment");

    if (index % 2 == 0)
    {
      out.print("Even");
    }
    else
    {
      out.print("Odd");
    }

    out.print("\">");

    String escaped = StringUtil.escapeUrls(comment.getContent());

    out.print(StringUtil.newLineToBr(escaped));

    Locale locale = Controller.getLocale(context);

    out.print("<br/><br/><span style=\"float:left\">");
    out.print(Message.get("comment.postedBy", locale));
    out.print(" " + comment.getUserLabel());
    out.print(" " + Formatter.formatCommentPublicationDateLong(comment, locale));
    out.print("</span><span style=\"float:right\">");
    out.print("<a id=\"linkDeleteComment" + index  + "\" href=\"" + UrlService.getCommentDeleteUrl(comment, UrlService.RELATIVE_CONTEXT_PATH) + "\" onclick=\"return confirm('" + Message.get("comment.delete.ask.singular", locale) + "')\">");
    out.print(Message.get("common.delete", locale));
    out.print("</a></span>");

    out.print("</div>");
  }

  /**
   * Returns the banner to display at the top of the page, or the empty
   * string: the banner matching the current time with the highest id
   * ({@link BannerService#current()}), as a div whose class carries the
   * banner's style. The message is rendered as escaped plain text and the
   * style is reduced to class-name characters — banners are inserted
   * through SQL, not through a form, so nothing validates them upstream.
   *
   * @return the banner HTML, or the empty string.
   */
  public static String getBanner()
  {
    Banner banner = Factory.get(BannerService.class).current();

    if (banner == null || Check.isEmpty(banner.getMessage()))
    {
      return "";
    }

    String style = Check.isEmpty(banner.getStyle()) ? "" : banner.getStyle().replaceAll("[^a-zA-Z0-9_-]", "");

    StringBuilder result = new StringBuilder();

    result.append("<div class=\"banner");

    if (!Check.isEmpty(style))
    {
      result.append(" ").append(style);
    }

    result.append("\">");
    result.append(StringUtil.newLineToBr(StringEscapeUtils.escapeHtml4(banner.getMessage())));
    result.append("</div>");

    return result.toString();
  }

  /**
   * Returns the footer for the given request.
   *
   * @param request the request.
   * @return the footer for the given request.
   */
  public static String getFooterWithUl(HttpServletRequest request)
  {
    Wiki wiki = (Wiki) request.getAttribute("wiki");

    // the wiki has a specific footer
    if (wiki != null && !Check.isEmpty(wiki.getFooter()))
    {
      return wiki.getFooter();
    }

    User user = SecurityService.getUserIfAny();

    Locale locale = Controller.getLocale(request);

    String helpUrl = Config.get("site.help.baseUrl") + locale.toString();

    StringBuilder result = new StringBuilder();

    result.append("<ul>");

    // sitemap
    if (wiki != null)
    {
      result.append("<li><a href=\"").append(wiki.getSitemapUrl()).append("\">").append(Message.get("common.sitemap", locale)).append("</a></li>");
    }

    String contactEmail = null;

    if (wiki != null)
    {
      contactEmail = wiki.getContactEmail();
    }

    // help, contact & accessibility
    result.append("<li><a href=\"").append(helpUrl).append("\">").append(Message.get("common.help", locale)).append("</a></li>");

    if (!Check.isEmpty(contactEmail))
    {
      result.append("<li><a href=\"mailto:").append(contactEmail).append("\">").append(Message.get("common.contact", locale)).append("</a></li>");
    }
    else
    {
      result.append("<li><a href=\"/public/contact.go\">").append(Message.get("common.contact", locale)).append("</a></li>");
    }

    result.append("<li><a href=\"" + Message.get("site.disclaimer.url", locale) + "\">" + Message.get("site.disclaimer.label", locale) + "</a></li>");

    result.append("<li><a href=\"").append(Message.get("site.accessibility.url", locale)).append("\">").append(Message.get("site.accessibility.label", locale)).append("</a></li>");

    result.append("<li class=\"copyright\">").append(Message.get("common.copyright", locale)).append("</li>");

    // login / logout link
    if (user == null)
    {
      result.append("<li class=\"login\"><a href=\"").append(UrlService.getLoginUrl(UrlService.RELATIVE_CONTEXT_PATH)).append("\">").append(Message.get("common.login", locale)).append("</a></li>");
    }
    else
    {
      // Get display name: label (Nom Prénom) first, then fallback chain
      String label = user.getLabel();
      String displayName;
      if (label != null && !label.trim().isEmpty() && !label.equals(" "))
      {
        displayName = label;
      }
      else
      {
        displayName = user.getUsername();
        if (displayName == null || displayName.trim().isEmpty())
        {
          displayName = user.getName();
        }
      }
      result.append("<li class=\"login\"><a href=\"").append(UrlService.getLogoutUrl(UrlService.RELATIVE_CONTEXT_PATH)).append("\">").append(Message.get("common.logout", locale)).append(" (").append(displayName).append(")</a></li>");
    }

    result.append("</ul>");

    return result.toString();
  }

  /**
   * Returns the role with a directory link, if any.
   *
   * @param context the PageContext.
   * @return the role with a directory link, if any.
   */
  public static String getLinkedRole(PageContext context, String attribute)
  {
    ObjectRole role = (ObjectRole) context.findAttribute(attribute);

    if (role == null)
    {
      return "";
    }

    String link = null;
    String principal = role.getPrincipalName();

    if (role.getPrincipalClassName().equals(EntraIdUser.class.getName()))
    {
      link = "https://people.epfl.ch/cgi-bin/people?id=" + principal;
    }
    else
    {
      if (principal.startsWith("U"))
      {
        link = "https://search.epfl.ch/search/ubrowse.action?acro=" + principal.substring(1);
      }
    }

    if (link != null)
    {
      return "<a href=\"" + link + "\" target=\"blank\">" + role.getPrincipalLabel() + "</a>";
    }

    return role.getPrincipalLabel();
  }

  /**
   * Returns the head CSS content.
   *
   * @param contextPath the context path.
   * @param wiki the wiki, can be null.
   * @return the head CSS content.
   */
  public static String getHeadCss(String contextPath, Wiki wiki)
  {
    StringBuilder result = new StringBuilder();

    // no wiki, a common page
    if (wiki == null)
    {
      result.append("<link href=\"").append(Config.get("site.css")).append("\" media=\"all\" rel=\"stylesheet\" type=\"text/css\" />\n");

      result.append("<link href=\"").append(contextPath).append("/static/css/polywiki.css\" media=\"all\" rel=\"stylesheet\" type=\"text/css\" />\n");

      return result.toString();
    }

    // the wiki has a special css
    if (Config.getBoolean("template." + wiki.getTemplateId() + ".css.allowCustom") && !Check.isEmpty(wiki.getCssUrl()))
    {
      result.append("<link href=\"").append(wiki.getCssUrl()).append("\" media=\"all\" rel=\"stylesheet\" type=\"text/css\" />\n");

      return result.toString();
    }

    // template css
    String templateCss = Config.get("template." + wiki.getTemplateId() + ".css.main");

    result.append("<link href=\"").append(templateCss).append("\" media=\"all\" rel=\"stylesheet\" type=\"text/css\" />\n");

    // theme css
    if (Config.getBoolean("template." + wiki.getTemplateId() + ".hasThemes"))
    {
      String themeCss = Config.get("theme." + wiki.getThemeId() + ".css");

      if (!Check.isEmpty(themeCss))
      {
        result.append("<link href=\"").append(themeCss).append("\" media=\"all\" rel=\"stylesheet\" type=\"text/css\" />\n");
      }
    }

    // common
    result.append("<link href=\"").append(contextPath).append("/static/css/polywiki.css\" media=\"all\" rel=\"stylesheet\" type=\"text/css\" />\n");

    return result.toString();
  }
}
