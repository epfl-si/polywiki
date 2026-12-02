/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.service;

import ch.epfl.kis.polywiki.system.Config;
import ch.epfl.kis.polywiki.system.Message;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

/**
 * Locale-aware date and price formatting with per-pattern caches. Ported
 * for the validator/price field (the full jar surface is kept). Phase 8 of
 * the Appilis ejection: faithful port of com.appilis.core.service.app.BaseFormatter.
 */
public abstract class BaseFormatter {

  private static final Map<String, DecimalFormat> _intFormats = new HashMap<String, DecimalFormat>();
  private static final Map<String, DecimalFormat> _priceFormats = new HashMap<String, DecimalFormat>();
  private static final Map<String, SimpleDateFormat> _dateFormats = new HashMap<String, SimpleDateFormat>();
  private static final Map<String, SimpleDateFormat> _datetimeFormats = new HashMap<String, SimpleDateFormat>();
  private static final TimeZone TIME_ZONE = TimeZone.getTimeZone(Config.get("appilis.timeZone"));

  public static String date(Date date, Locale locale) {
    SimpleDateFormat format = _dateFormats.get("appilis.format.date." + locale.toString());
    if (format == null) {
      format = new SimpleDateFormat(Message.get("appilis.format.date", locale));
      format.setTimeZone(TIME_ZONE);
      _dateFormats.put("appilis.format.date." + locale.toString(), format);
    }
    return format.format(date);
  }

  public static String time(Date date, Locale locale) {
    SimpleDateFormat format = _dateFormats.get("appilis.format.time." + locale.toString());
    if (format == null) {
      format = new SimpleDateFormat(Message.get("appilis.format.time", locale));
      format.setTimeZone(TIME_ZONE);
      _dateFormats.put("appilis.format.time." + locale.toString(), format);
    }
    return format.format(date);
  }

  public static String datetime(Date datetime, Locale locale) {
    if (datetime == null) {
      return "-";
    }
    SimpleDateFormat format = _datetimeFormats.get("appilis.format.datetime." + locale.toString());
    if (format == null) {
      format = new SimpleDateFormat(Message.get("appilis.format.datetime", locale));
      format.setTimeZone(TIME_ZONE);
      _datetimeFormats.put("appilis.format.datetime." + locale.toString(), format);
    }
    return format.format(datetime);
  }

  public static String price(double price, Locale locale) {
    return price(price, false, false, locale);
  }

  public static String price(double price, boolean ignoreZero, boolean includeCurrency, Locale locale) {
    DecimalFormat format;
    if (price == 0.0 && ignoreZero) {
      return "";
    }
    double modulo = price % 1.0;
    if (modulo == 0.0) {
      format = _priceFormats.get("appilis.format.price.int.pattern." + locale.toString());
      if (format == null) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator(Message.getChar("appilis.format.number.groupingSeparator", locale));
        format = new DecimalFormat(Message.get("appilis.format.price.int.pattern", locale), symbols);
        _priceFormats.put("appilis.format.price.int.pattern." + locale.toString(), format);
      }
    }
    else {
      format = _priceFormats.get("appilis.format.price.double.pattern." + locale.toString());
      if (format == null) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setDecimalSeparator(Message.getChar("appilis.format.number.decimalSeparator", locale));
        symbols.setGroupingSeparator(Message.getChar("appilis.format.number.groupingSeparator", locale));
        format = new DecimalFormat(Message.get("appilis.format.price.double.pattern", locale), symbols);
        _priceFormats.put("appilis.format.price.double.pattern." + locale.toString(), format);
      }
    }
    if (includeCurrency) {
      return format.format(price) + " " + Message.get("appilis.format.price.currency", locale);
    }
    return format.format(price);
  }

  public static String intNumber(long number, Locale locale) {
    DecimalFormat format = _intFormats.get("appilis.format.int.pattern." + locale.toString());
    if (format == null) {
      DecimalFormatSymbols symbols = new DecimalFormatSymbols();
      symbols.setDecimalSeparator(Message.getChar("appilis.format.number.decimalSeparator", locale));
      symbols.setGroupingSeparator(Message.getChar("appilis.format.number.groupingSeparator", locale));
      format = new DecimalFormat(Message.get("appilis.format.int.pattern", locale), symbols);
      _intFormats.put("appilis.format.int.pattern." + locale.toString(), format);
    }
    return format.format(number);
  }
}
