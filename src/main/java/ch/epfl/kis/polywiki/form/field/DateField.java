/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import ch.epfl.kis.polywiki.system.Message;
import ch.epfl.kis.polywiki.util.Check;
import ch.epfl.kis.polywiki.util.DateUtil;

import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;

/**
 * A day/month/year select triple. The unquoted HTML attribute syntax and
 * the raw calendar field numbers are from the jar. Phase 8 of the Appilis
 * ejection: faithful port of com.appilis.core.form.field.DateField.
 */
public class DateField
  extends Field {

  private int _yearFrom;
  private int _yearTo;
  private boolean _selectTodayByDefault;
  private int _defaultYear;
  private int _defaultMonth;

  public DateField(String name, String label, boolean required) {
    super(name, label, required);
  }

  @Override
  public void printBody() throws IOException {
    int i;
    printStart();
    Locale locale = getLocale();
    String dayLabel = Message.get("com.appilis.core.form.field.DateField.day.label", locale);
    String monthLabel = Message.get("com.appilis.core.form.field.DateField.month.label", locale);
    String[] monthLabels = new String[] {Message.get("com.appilis.core.form.field.DateField.january", locale), Message.get("com.appilis.core.form.field.DateField.february", locale), Message.get("com.appilis.core.form.field.DateField.march", locale), Message.get("com.appilis.core.form.field.DateField.april", locale), Message.get("com.appilis.core.form.field.DateField.may", locale), Message.get("com.appilis.core.form.field.DateField.june", locale), Message.get("com.appilis.core.form.field.DateField.july", locale), Message.get("com.appilis.core.form.field.DateField.august", locale), Message.get("com.appilis.core.form.field.DateField.september", locale), Message.get("com.appilis.core.form.field.DateField.october", locale), Message.get("com.appilis.core.form.field.DateField.november", locale), Message.get("com.appilis.core.form.field.DateField.december", locale)};
    Object value = getValue();
    Date valueDate = value instanceof String ? DateUtil.parseIsoDate((String)value) : (Date)value;
    GregorianCalendar calendar = null;
    if (valueDate == null) {
      if (_selectTodayByDefault) {
        calendar = new GregorianCalendar();
      }
    }
    else {
      calendar = new GregorianCalendar();
      calendar.setTime(valueDate);
    }
    _out.print("<select name=" + _name + "_day>");
    _out.print("<option value=''>" + dayLabel);
    for (i = 1; i <= 31; ++i) {
      _out.print("<option");
      if (calendar != null && i == calendar.get(5)) {
        _out.print(" selected");
      }
      _out.print(">" + i);
    }
    _out.print("</select> ");
    _out.print("<select name=" + _name + "_month>");
    _out.print("<option value=''>" + monthLabel);
    for (i = 0; i < monthLabels.length; ++i) {
      _out.print("<option value=" + i);
      if (calendar != null && i == calendar.get(2)) {
        _out.print(" selected");
      }
      else if (calendar == null && i == _defaultMonth) {
        _out.print(" selected");
      }
      _out.print(">" + monthLabels[i]);
    }
    _out.print("</select> ");
    _out.print("<select name=" + _name + "_year>");
    for (i = _yearFrom; i <= _yearTo; ++i) {
      _out.print("<option");
      if (calendar != null && i == calendar.get(1)) {
        _out.print(" selected");
      }
      else if (calendar == null && i == _defaultYear) {
        _out.print(" selected");
      }
      _out.print(">" + i);
    }
    _out.print("</select>");
    printEnd();
  }

  @Override
  public String getFocusFieldName() {
    return _name + "_day";
  }

  public int getYearFrom() {
    return _yearFrom;
  }

  public void setYearFrom(int yearFrom) {
    _yearFrom = yearFrom;
  }

  public int getYearTo() {
    return _yearTo;
  }

  public void setYearTo(int yearTo) {
    _yearTo = yearTo;
  }

  public boolean isSelectTodayByDefault() {
    return _selectTodayByDefault;
  }

  public void setSelectTodayByDefault(boolean selectTodayByDefault) {
    _selectTodayByDefault = selectTodayByDefault;
  }

  public int getDefaultYear() {
    return _defaultYear;
  }

  public void setDefaultYear(int defaultYear) {
    _defaultYear = defaultYear;
  }

  public int getDefaultMonth() {
    return _defaultMonth;
  }

  public void setDefaultMonth(int defaultMonth) {
    _defaultMonth = defaultMonth;
  }

  public static Date requestToValue(HttpServletRequest request, String parameter) {
    int day = getParameter(request, parameter + "_day");
    int month = getParameter(request, parameter + "_month");
    int year = getParameter(request, parameter + "_year");
    if (day == -1 || month == -1 || year == -1) {
      return null;
    }
    GregorianCalendar calendar = new GregorianCalendar();
    calendar.set(5, day);
    calendar.set(2, month);
    calendar.set(1, year);
    return calendar.getTime();
  }

  private static int getParameter(HttpServletRequest request, String attribute) {
    String value = request.getParameter(attribute);
    if (value == null || Check.isEmpty(value)) {
      return -1;
    }
    try {
      return Integer.parseInt(request.getParameter(attribute));
    }
    catch (NumberFormatException e) {
      return -1;
    }
  }
}
