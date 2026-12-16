/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.model;

import java.util.Date;

/**
 * A time-windowed banner shown at the top of the front-office pages. Of the
 * banners matching the current time (after their start, before their end),
 * the one with the highest id wins — see BannerService.current(). Banners
 * carry no authorship: they are inserted through SQL for now, and the
 * message is rendered as escaped plain text by WebViewService.getBanner().
 */
public class Banner extends BusinessObject
{
  private Date _start;
  private Date _end;
  private String _message;
  private String _style;

  public Date getStart()
  {
    return _start;
  }

  public void setStart(Date start)
  {
    _start = start;
  }

  public Date getEnd()
  {
    return _end;
  }

  public void setEnd(Date end)
  {
    _end = end;
  }

  public String getMessage()
  {
    return _message;
  }

  public void setMessage(String message)
  {
    _message = message;
  }

  /**
   * The CSS class appended to the banner div (e.g. "alert", "notice").
   */
  public String getStyle()
  {
    return _style;
  }

  public void setStyle(String style)
  {
    _style = style;
  }
}
