/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form.field;

import ch.epfl.kis.polywiki.form.Form;
import ch.epfl.kis.polywiki.system.Message;
import ch.epfl.kis.polywiki.util.Check;
import ch.epfl.kis.polywiki.util.StringUtil;

import jakarta.servlet.jsp.JspWriter;
import jakarta.servlet.jsp.PageContext;

import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Base class of the form fields: label/error/help-text table rendering
 * around an abstract printBody(). Phase 8 of the Appilis ejection: faithful
 * port of com.appilis.core.form.field.Field.
 */
public abstract class Field {

  protected JspWriter _out;
  protected PageContext _pageContext;
  protected boolean _required;
  protected Object _value;
  protected Map _values = new HashMap();
  protected String _error;
  protected String _name;
  protected String _focusField;
  protected String _label;
  protected String _helpText = "";
  protected String _prefix;
  protected String _suffix;
  protected String _extraHtml;
  protected String _advice;
  protected Form _form;
  protected Locale _locale;
  protected int _helpTextRowSpan = 1;
  protected String _cssClass;
  protected boolean _spellCheck;
  boolean _hasBlankHelpText = true;

  public Field() {
  }

  public Field(String name, String label, boolean required) {
    _name = name;
    _label = label;
    _required = required;
  }

  public void print() throws IOException {
    if (_error != null) {
      printError();
    }
    printBody();
  }

  public boolean isMobile() {
    return getForm().isMobile();
  }

  protected abstract void printBody() throws IOException;

  protected void printHiddenValue() throws IOException {
    if (getValue() != null && !getValue().equals("")) {
      _out.print("<input type=\"hidden\" name=\"" + _name + "\" value=\"" + getValue() + "\">");
    }
  }

  protected void printLabel() throws IOException {
    if (Check.isEmpty(_label)) {
      _out.print("<td></td>");
    }
    else {
      _out.print("<td class=\"formLabel\">");
      _out.print("<label for=\"" + getId() + "\">");
      _out.print(Message.get(_label, _locale));
      _out.print("</label>");
      _out.print("</td>");
    }
  }

  protected void printCss() throws IOException {
    if (hasError()) {
      _out.print(" class=\"formError");
      if (_cssClass != null) {
        _out.print(" " + _cssClass);
      }
      _out.print("\"");
    }
    else if (_cssClass != null) {
      _out.print(" class=\"" + _cssClass + "\"");
    }
  }

  protected void printPrefix() throws IOException {
    if (_prefix != null) {
      if (isMobile()) {
        _out.print(Message.get(_prefix, _locale));
      }
      else {
        _out.print(Message.get(_prefix, _locale));
      }
    }
  }

  protected void printSuffix() throws IOException {
    if (_suffix != null) {
      _out.print(" " + Message.get(_suffix, _locale));
    }
  }

  protected void printHelpText() throws IOException {
    if (!_form.getShowHelpText() || _helpText == null) {
      return;
    }
    _out.print("<td class=\"formHelp\"");
    if (_helpTextRowSpan > 1) {
      _out.print(" rowspan=\"" + _helpTextRowSpan + "\"");
    }
    _out.print(">");
    String helpText = Message.get(_helpText, _locale);
    if ("".equals(helpText)) {
      _out.print("");
    }
    else {
      _out.print("<ul><li>" + helpText + "</li></ul>");
    }
    _out.print("</td>");
  }

  protected void printRequiredString() throws IOException {
    if (_required && _form.getShowRequiredString()) {
      _out.print(" " + _form.getRequiredString());
    }
  }

  protected void printError() throws IOException {
    _out.print("<tr>");
    if (!isMobile()) {
      _out.print("<td></td>");
    }
    _out.print("<td class=\"formError\">" + _error + "</td>");
    if (_hasBlankHelpText) {
      _form.printHelpText("");
    }
    _out.print("</tr>\n");
  }

  protected void printAdvice() throws IOException {
    if (_advice != null && _form.getShowAdvice()) {
      if (isMobile()) {
        _out.print("\n<tr>");
        _out.print("<td class=\"formAdvice\"> " + Message.get(_advice, _locale) + "</td>");
        _out.print("</tr>");
      }
      else {
        _out.print("\n<tr><td></td>");
        _out.print("<td class=\"formAdvice\"> " + Message.get(_advice, _locale) + "</td>");
        _out.print("</tr>");
      }
    }
  }

  protected void printStart() throws IOException {
    if (isMobile()) {
      if (!Check.isEmpty(_label)) {
        _out.print("<tr>");
        printLabel();
        _out.print("</tr>\n");
      }
      _out.print("<tr><td>");
      printPrefix();
    }
    else {
      _out.print("<tr>");
      printLabel();
      _out.print("<td>");
      printPrefix();
    }
  }

  protected void printEnd() throws IOException {
    printSuffix();
    printRequiredString();
    _out.print("</td>");
    printHelpText();
    _out.print("</tr>");
    printAdvice();
  }

  protected String escapeStringValue(String value) {
    return StringUtil.escapeDoubleQuote(value);
  }

  public boolean hasSeveralInputs() {
    return getInputs().length > 1;
  }

  public boolean hasError() {
    return _error != null && !_error.equals("");
  }

  public boolean isRequired() {
    return _required;
  }

  public void setRequired(boolean required) {
    _required = required;
  }

  public Object getValue() {
    return _value;
  }

  public Field setValue(Object value) {
    _value = value;
    _values.put(_name, value);
    return this;
  }

  public void addValue(Object key, Object value) {
    _values.put(key, value);
  }

  public Map getValues() {
    return _values;
  }

  public void setValues(Map values) {
    _values = values;
  }

  public String getError() {
    return _error;
  }

  public void setError(String error) {
    _error = error;
  }

  public String getName() {
    return _name;
  }

  public String getId() {
    return _form.getName() + StringUtil.upperCaseFirstChar(_name);
  }

  public String[] getInputs() {
    return new String[] {_name};
  }

  public Field setName(String name) {
    _name = name;
    return this;
  }

  public Field setLabel(String label) {
    _label = label;
    return this;
  }

  public Field setExtraHtml(String extraHtml) {
    _extraHtml = extraHtml;
    return this;
  }

  public Field setHelpText(String helpText) {
    _helpText = helpText;
    return this;
  }

  public Field setSuffix(String suffix) {
    _suffix = suffix;
    return this;
  }

  public Field setPrefix(String prefix) {
    _prefix = prefix;
    return this;
  }

  public String getPrefix() {
    return _prefix;
  }

  public int getHelpTextRowSpan() {
    return _helpTextRowSpan;
  }

  public Field setHelpTextRowSpan(int helpTextRowSpan) {
    _helpTextRowSpan = helpTextRowSpan;
    return this;
  }

  public Form getForm() {
    return _form;
  }

  public void setForm(Form form) {
    _form = form;
  }

  public JspWriter getOut() {
    return _out;
  }

  public void setOut(JspWriter out) {
    _out = out;
  }

  public PageContext getPageContext() {
    return _pageContext;
  }

  public void setPageContext(PageContext pageContext) {
    _pageContext = pageContext;
  }

  public String getCssClass() {
    return _cssClass;
  }

  public void setCssClass(String cssClass) {
    _cssClass = cssClass;
  }

  public boolean hasSpellCheck() {
    return _spellCheck;
  }

  public void setSpellCheck(boolean spellCheck) {
    _spellCheck = spellCheck;
  }

  public String getAdvice() {
    return _advice;
  }

  public Locale getLocale() {
    return _locale;
  }

  public void setLocale(Locale locale) {
    _locale = locale;
  }

  public String getFocusFieldName() {
    return _name;
  }

  public void setFocusField(String focusField) {
    _focusField = focusField;
  }

  public Field setAdvice(String advice) {
    if ("".equals(advice)) {
      advice = null;
    }
    _advice = advice;
    return this;
  }

  public void setHasBlankHelpText(boolean hasBlankHelpText) {
    _hasBlankHelpText = hasBlankHelpText;
  }

  boolean hasErrorHelpText() {
    return _hasBlankHelpText;
  }
}
