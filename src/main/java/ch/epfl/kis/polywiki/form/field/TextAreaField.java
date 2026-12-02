/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import ch.epfl.kis.polywiki.system.Message;
import ch.epfl.kis.polywiki.util.Check;

import java.io.IOException;

import org.apache.commons.lang.StringEscapeUtils;

/**
 * A multi-line text input with mobile-specific rendering. Phase 8 of the
 * Appilis ejection: faithful port of
 * com.appilis.core.form.field.TextAreaField.
 */
public class TextAreaField
  extends Field {

  private int _cols;
  private int _rows;

  public TextAreaField(String name, String label, boolean required, int cols, int rows) {
    super(name, label, required);
    _cols = cols;
    _rows = rows;
  }

  @Override
  public void printBody() throws IOException {
    if (isMobile()) {
      printBodyMobile();
      return;
    }
    _out.print("<tr>");
    if (Check.isEmpty(_label)) {
      _out.print("<td colspan=\"2\">");
    }
    else {
      _out.print("<td class=\"formLabel\" style=\"vertical-align:top\">");
      _out.print("<label for=\"" + getId() + "\">");
      _out.print(Message.get(_label, _locale));
      _out.print("</label>");
      _out.print("</td>");
      _out.print("<td>");
    }
    String value = (String)getValue();
    printPrefix();
    _out.write("<textarea id=\"" + getId() + "\" name=\"" + getName() + "\" cols=\"" + _cols + "\" rows=\"" + _rows + "\"");
    if (_spellCheck) {
      _out.write(" spellcheck=\"true\"");
    }
    printCss();
    _out.write(">");
    if (value != null) {
      _out.write(StringEscapeUtils.escapeHtml((String)value));
    }
    _out.write("</textarea>");
    printEnd();
  }

  @Override
  protected void printSuffix() throws IOException {
    if (_suffix != null) {
      _out.print("<br/>" + Message.get(_suffix, _locale));
    }
  }

  public void printBodyMobile() throws IOException {
    printStart();
    String value = (String)getValue();
    printPrefix();
    _out.write("<textarea id=\"" + getId() + "\" name=\"" + getName() + "\" cols=\"" + _cols + "\" rows=\"" + _rows + "\">");
    if (value != null) {
      _out.write(StringEscapeUtils.escapeHtml((String)value));
    }
    _out.write("</textarea>");
    printEnd();
  }

  public int getCols() {
    return _cols;
  }

  public void setCols(int cols) {
    _cols = cols;
  }

  public int getRows() {
    return _rows;
  }

  public void setRows(int rows) {
    _rows = rows;
  }
}
