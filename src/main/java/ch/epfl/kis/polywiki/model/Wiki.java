/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.model;

import ch.epfl.kis.polywiki.system.*;
import com.appilis.core.model.*;
import com.appilis.core.system.*;
import ch.epfl.kis.polywiki.util.*;

import java.util.*;

/**
 * Wiki
 */
public class Wiki extends BusinessObject
{
  @Attribute
      (
          type = BusinessObject.TYPE_TEXT,
          regexp = Constants.WIKI_NAME_REGEXP,
          regexpError = "error.wiki.name.invalid",
          startsWithLetterOrDigit = true,
          startsWithLetterOrDigitError = "error.wiki.name.doesNotStartWithLetterOrDigit",
          endsWithLetterOrDigit = true,
          endsWithLetterOrDigitError = "error.wiki.name.doesNotEndWithLetterOrDigit",
          lowerCase = true,
          size = 15,
          maxLength = 40
      )
  private String _name;

  @Attribute
      (
          type = BusinessObject.TYPE_TEXT,
          size = 15,
          maxLength = 40,
          startsWithLetterOrDigit = true,
          startsWithLetterOrDigitError = "error.wiki.label.doesNotStartWithLetterOrDigit",
          uppercaseFirstChar = true
      )
  private String _label;

  @Attribute
      (
          type = BusinessObject.TYPE_BIG_TEXT,
          startsWithLetterOrDigit = true,
          maxLength = 1000,
          cols = 50,
          rows = 10,
          maxCaps = 40
      )
  private String _description;

  @Attribute
      (
          type = BusinessObject.TYPE_INT_ENUM,
          intEnumKey = "wiki.templateId.label"
      )
  private int _templateId;

  @Attribute
      (
          type = BusinessObject.TYPE_INT_ENUM,
          intEnumKey = "wiki.themeId.label",
          required = false
      )
  private int _themeId;

  @Attribute
      (
          type = BusinessObject.TYPE_EMAIL,
          required = false
      )
  private String _contactEmail;

  @Attribute
      (
          type = BusinessObject.TYPE_BIG_TEXT,
          removeHtmlTags = false,
          required = false,
          maxLength = 1000
      )
  private String _head;

  @Attribute
      (
          type = BusinessObject.TYPE_URL,
          required = false,
          maxLength = 255
      )
  private String _cssUrl;

  @Attribute
      (
          type = BusinessObject.TYPE_BIG_TEXT,
          removeHtmlTags = false,
          required = false,
          maxLength = 1000
      )
  private String _footer;

  @Attribute
      (
          type = BusinessObject.TYPE_BOOLEAN,
          required = false
      )
  private boolean _isPublic;

  private Date _created;
  private String _userId;
  private String _userLabel;
  private String _footprint;
  private String _baseUrl;

  /**
   * The link used when the wiki logo is clicked.
   */
  private String _logoLink;
  private String _languages;

  public int getTemplateId()
  {
    return _templateId;
  }

  public void setTemplateId(int templateId)
  {
    _templateId = templateId;
  }

  public int getThemeId()
  {
    return _themeId;
  }

  public void setThemeId(int themeId)
  {
    _themeId = themeId;
  }

  public String getLabel()
  {
    return _label;
  }

  public void setLabel(String label)
  {
    _label = label;
  }

  public String getName()
  {
    return _name;
  }

  public void setName(String name)
  {
    _name = name;
  }

  public String getBaseUrl()
  {
    return _baseUrl;
  }

  public void setBaseUrl(String baseUrl)
  {
    _baseUrl = baseUrl;
  }

  public String getDescription()
  {
    return _description;
  }

  public void setDescription(String description)
  {
    _description = description;
  }

  public Date getCreated()
  {
    return _created;
  }

  public void setCreated(Date created)
  {
    _created = created;
  }

  public String getUserId()
  {
    return _userId;
  }

  public void setUserId(String userId)
  {
    _userId = userId;
  }

  public String getUserLabel()
  {
    return _userLabel;
  }

  public void setUserLabel(String userLabel)
  {
    _userLabel = userLabel;
  }

  public String getFootprint()
  {
    return _footprint;
  }

  public void setFootprint(String footprint)
  {
    _footprint = footprint;
  }

  public String getCssUrl()
  {
    return _cssUrl;
  }

  public void setCssUrl(String cssUrl)
  {
    _cssUrl = cssUrl;
  }

  public String getHead()
  {
    return _head;
  }

  public void setHead(String head)
  {
    _head = head;
  }

  public String getFooter()
  {
    return _footer;
  }

  public void setFooter(String footer)
  {
    _footer = footer;
  }

  public String getLogoLink()
  {
    return _logoLink;
  }

  public void setLogoLink(String logoLink)
  {
    _logoLink = logoLink;
  }

  public boolean getIsPublic()
  {
    return _isPublic;
  }

  public void setIsPublic(boolean isPublic)
  {
    _isPublic = isPublic;
  }

  public String getLanguages()
  {
    return _languages;
  }

  public void setLanguages(String languages)
  {
    _languages = languages;
  }

  public String getContactEmail()
  {
    return _contactEmail;
  }

  public void setContactEmail(String contactEmail)
  {
    _contactEmail = contactEmail;
  }

  /**
   * Returns the wiki sitemap url.
   *
   * @return the wiki sitemap url.
   */
  public String getSitemapUrl()
  {
    return getAbsoluteUrl() + "/" + Page.SITEMAP_NAME;
  }

  /**
   * Returns the editor CSS used for this wiki.
   *
   * @return the editor CSS used for this wiki.
   */
  public String getEditorCss()
  {
    if (Config.getBoolean("template." + _templateId + ".css.allowCustom") && !Check.isEmpty(_cssUrl))
    {
      return _cssUrl;
    }

    return Config.get("template." + _templateId + ".css.editor");
  }

  public String getAbsoluteUrl()
  {
    if (Check.isEmpty(_baseUrl))
    {
      return Constants.SITE_BASE_URL_SECURE + "/" + _name;
    }
    else
    {
      return "https://" + _baseUrl;
    }
  }
}