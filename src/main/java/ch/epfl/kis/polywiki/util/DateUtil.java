/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;

/**
 * Date helpers: RFC-822 formatting for the RSS feeds, ISO parsing for the
 * archives, day arithmetic. Phase 7 of the Appilis ejection: faithful port
 * of com.appilis.core.util.DateUtil (the rss JSPs consume formatRfc822Date).
 */
public class DateUtil {

  private static final long MILLISECONDS_IN_HOUR = 3600000L;
  private static final long MILLISECONDS_IN_DAY = 86400000L;
  private static final SimpleDateFormat ISO_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd");
  private static final SimpleDateFormat ISO_DATETIME_FORMAT = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
  private static final SimpleDateFormat RFC_822_FORMAT = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH);

  public static boolean isToday(Date date) {
    return isSameDate(new Date(), date);
  }

  public static boolean isSameDate(Date date1, Date date2) {
    GregorianCalendar c1 = new GregorianCalendar();
    c1.setTime(date1);
    GregorianCalendar c2 = new GregorianCalendar();
    c2.setTime(date2);
    return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) && c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR);
  }

  public static boolean isSameMonth(Date date1, Date date2) {
    GregorianCalendar c1 = new GregorianCalendar();
    c1.setTime(date1);
    GregorianCalendar c2 = new GregorianCalendar();
    c2.setTime(date2);
    return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) && c1.get(Calendar.MONTH) == c2.get(Calendar.MONTH);
  }

  public static boolean isSameDate(long date1, long date2) {
    return isSameDate(new Date(date1), new Date(date2));
  }

  public static boolean isSameTime(long date1, long date2, long allowedDifference) {
    return Math.abs(date1 - date2) <= allowedDifference;
  }

  public static boolean isSameTime(Date date1, Date date2, long allowedDifference) {
    return isSameTime(date1.getTime(), date2.getTime(), allowedDifference);
  }

  public static int getCurrentYear() {
    GregorianCalendar calendar = new GregorianCalendar();
    return calendar.get(Calendar.YEAR);
  }

  public static String formatIsoDate(Date date) {
    return ISO_DATE_FORMAT.format(date);
  }

  public static String formatRfc822Date(Date date) {
    return RFC_822_FORMAT.format(date);
  }

  public static String formatIsoDatetime(Date date) {
    return ISO_DATETIME_FORMAT.format(date);
  }

  public static Date parseIsoDate(String source) {
    try {
      if (source == null) {
        return null;
      }
      String yearString = source.substring(0, 4);
      String monthString = source.substring(5, 7);
      String dayString = source.substring(8, 10);
      if (monthString.charAt(0) == '0') {
        monthString = monthString.substring(1);
      }
      if (dayString.charAt(0) == '0') {
        dayString = dayString.substring(1);
      }
      int year = Integer.parseInt(yearString);
      int month = Integer.parseInt(monthString) - 1;
      int day = Integer.parseInt(dayString);
      GregorianCalendar calendar = new GregorianCalendar(year, month, day);
      return calendar.getTime();
    }
    catch (Exception e) {
      return null;
    }
  }

  public static void clearSubDayFields(Calendar calendar) {
    calendar.clear(Calendar.HOUR_OF_DAY);
    calendar.clear(Calendar.HOUR);
    calendar.clear(Calendar.MINUTE);
    calendar.clear(Calendar.SECOND);
    calendar.clear(Calendar.MILLISECOND);
  }

  public static int daysBetweenDates(Date firstDate, Date secondDate) {
    return daysBetweenDates(firstDate.getTime(), secondDate.getTime());
  }

  public static int daysBetweenDates(long firstTime, long secondTime) {
    GregorianCalendar calendar1 = new GregorianCalendar();
    GregorianCalendar calendar2 = new GregorianCalendar();
    calendar1.setTimeInMillis(firstTime);
    calendar2.setTimeInMillis(secondTime);
    clearSubDayFields(calendar1);
    clearSubDayFields(calendar2);
    long elapsed = calendar2.getTimeInMillis() - calendar1.getTimeInMillis();
    return (int) (elapsed / MILLISECONDS_IN_DAY);
  }
}
