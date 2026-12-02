/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.text.Normalizer;

import org.apache.commons.io.IOUtils;

/**
 * String helpers beyond the basics.
 *
 * Port of the jar com.appilis.core.util.StringAdvancedUtil during the
 * Appilis ejection (phase 9). Only tests ever called it, so it lives in the
 * test sources; behavior unchanged.
 */
public class StringAdvancedUtil {

  public static String slug(String string) {
    if (string == null) {
      return null;
    }
    string = string.toLowerCase();
    string = string.trim();
    StringBuilder builder = new StringBuilder();
    for (char c : string.toCharArray()) {
      if (Character.isLetter(c) || Character.isDigit(c)) {
        builder.append(c);
        continue;
      }
      builder.append('-');
    }
    string = builder.toString();
    string = Normalizer.normalize(string, Normalizer.Form.NFD);
    string = string.replaceAll("[^\\p{ASCII}]", "");
    string = StringUtil.removeDuplicates(string, '-');
    if (string.endsWith("-")) {
      string = StringUtil.removeLastChar(string);
    }
    return string;
  }

  public static String searchFriendly(String string) {
    if (string == null) {
      return null;
    }
    string = string.toLowerCase();
    string = StringUtil.alphanumeric(string, " ");
    string = Normalizer.normalize(string, Normalizer.Form.NFD);
    string = string.replaceAll("[^\\p{ASCII}]", "");
    string = StringUtil.removeDuplicateWhitespace(string);
    return string;
  }

  public static String inputStreamToString(InputStream in) throws IOException {
    StringWriter writer = new StringWriter();
    IOUtils.copy(in, writer);
    return writer.toString();
  }
}
