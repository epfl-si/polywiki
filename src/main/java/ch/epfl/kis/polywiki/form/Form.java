/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.form;

import ch.epfl.kis.polywiki.form.field.BlankField;
import ch.epfl.kis.polywiki.form.field.CaptchaField;
import ch.epfl.kis.polywiki.form.field.CheckboxField;
import ch.epfl.kis.polywiki.form.field.EmailField;
import ch.epfl.kis.polywiki.form.field.Field;
import ch.epfl.kis.polywiki.form.field.FileField;
import ch.epfl.kis.polywiki.form.field.GroupField;
import ch.epfl.kis.polywiki.form.field.HiddenField;
import ch.epfl.kis.polywiki.form.field.LabelField;
import ch.epfl.kis.polywiki.form.field.PasswordField;
import ch.epfl.kis.polywiki.form.field.PriceField;
import ch.epfl.kis.polywiki.form.field.RadioField;
import ch.epfl.kis.polywiki.form.field.SectionField;
import ch.epfl.kis.polywiki.form.field.SelectField;
import ch.epfl.kis.polywiki.form.field.SelectWithCheckboxField;
import ch.epfl.kis.polywiki.form.field.TextAreaField;
import ch.epfl.kis.polywiki.form.field.TextField;
import ch.epfl.kis.polywiki.form.field.YesOrNoField;
import ch.epfl.kis.polywiki.model.Attribute;
import ch.epfl.kis.polywiki.service.AnnotationService;
import ch.epfl.kis.polywiki.system.Message;
import ch.epfl.kis.polywiki.system.mvc.controller.Controller;
import ch.epfl.kis.polywiki.util.ArrayUtil;
import ch.epfl.kis.polywiki.util.NumberUtil;
import ch.epfl.kis.polywiki.util.StringUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.jsp.JspWriter;
import jakarta.servlet.jsp.PageContext;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Base class of the HTML forms: builds the field list (driven by the
 * model {@link Attribute} metadata through
 * {@link AnnotationService#getAttribute}), then renders it as a table.
 * The com.appilis.core.form.Form.* message keys keep their jar names.
 * Phase 8 of the Appilis ejection: faithful port of
 * com.appilis.core.form.Form.
 */
public abstract class Form {

  public static final String METHOD_POST = "post";
  public static final int MODE_INSERT = 0;
  public static final int MODE_UPDATE = 1;
  public static final int MODE_ADMIN_INSERT = 2;
  public static final int MODE_ADMIN_UPDATE = 3;
  public static final String ENCTYPE_MULTIPART_FORM_DATA = "multipart/form-data";
  public static final String CSS_BOX = "formBox";
  public static final String CSS_HELP_TEXT = "formHelp";
  public static final String CSS_HEADER = "formHeader";
  public static final String CSS_ERROR_HEADER = "formErrorHeader";
  public static final String CSS_SUBMIT = "formSubmit";
  public static final String CSS_ERROR = "formError";
  public static final String CSS_ADVICE = "formAdvice";

  private Map<String, Object> _values;
  private Map<String, String> _errors;
  private List<Field> _fields = new ArrayList<Field>();
  private int _mode;
  protected PageContext _pageContext;
  protected HttpServletRequest _request;
  protected HttpSession _session;
  protected Locale _locale;
  protected JspWriter _out;
  private String _name;
  private String _method = "post";
  private String _action;
  private String _enctype;
  private boolean _showRequiredString = false;
  private boolean _showHelpText = false;
  private boolean _showAdvice = true;
  private String _requiredString = "<span class=\"required\">*</span>";
  private String _submitButtonLabel;
  private boolean _showErrorHeader = true;
  private String _formHeader;
  private String _focusField;
  private Class _modelClass;
  private String _cssSubmit = "formSubmit";
  private boolean _isMobile = false;

  public Form(PageContext context) {
    this(context, null, 0);
  }

  public Form(PageContext context, int mode) {
    this(context, null, mode);
  }

  public Form(PageContext context, String action, int mode) {
    this(context, action, mode, null, null);
    _values = (Map)context.getRequest().getAttribute("a6Values");
    _errors = (Map)context.getRequest().getAttribute("a6Errors");
    if (isUpdateMode()) {
      hidden("id");
    }
  }

  public Form(PageContext context, String action, int mode, Map values, Map errors) {
    _pageContext = context;
    if (action == null) {
      action = (String)context.getRequest().getAttribute("a6Path");
    }
    _action = action;
    _session = context.getSession();
    _request = (HttpServletRequest)context.getRequest();
    _locale = Controller.getLocale(_request);
    _out = context.getOut();
    _mode = mode;
    _values = values;
    _errors = errors;
    _isMobile = Controller.isClientTypeMobile(_request);
    if (_isMobile) {
      _showHelpText = false;
    }
    _submitButtonLabel = Message.get("com.appilis.core.form.Form.submitButtonLabel", _locale);
  }

  public void print() throws IOException {
    prepare();
    printStart();
    for (Field field : _fields) {
      field.print();
      _out.print("\n");
    }
    printEnd();
  }

  private void prepare() {
    if (_name == null) {
      _name = StringUtil.lowerCaseFirstChar(this.getClass().getSimpleName());
    }
    for (int i = 0; i < _fields.size(); ++i) {
      Field current = _fields.get(i);
      int extraHelpTextRowSpan = current.getHelpTextRowSpan() - 1;
      if (current.getAdvice() != null) {
        --extraHelpTextRowSpan;
      }
      int neededExtraRowSpan = 0;
      for (int j = 0; j < extraHelpTextRowSpan; ++j) {
        Field followingField = _fields.get(i + j + 1);
        if (!followingField.hasError()) continue;
        ++neededExtraRowSpan;
        followingField.setHasBlankHelpText(false);
      }
      current.setHelpTextRowSpan(current.getHelpTextRowSpan() + neededExtraRowSpan);
    }
  }

  public void add(Field field) {
    if (field == null) {
      return;
    }
    setupField(field);
    if (field instanceof GroupField) {
      Collection subfields = ((GroupField)field).getFields();
      for (Object subfield : subfields) {
        add((Field)subfield);
      }
    }
    _fields.add(field);
  }

  private void setupField(Field field) {
    String[] inputs;
    field.setForm(this);
    field.setLocale(_locale);
    if (_values != null && field.getValue() == null) {
      for (String input : inputs = field.getInputs()) {
        if (_values.get(input) == null) continue;
        if (inputs.length > 1) {
          field.addValue(input, _values.get(input));
          continue;
        }
        field.setValue(_values.get(input));
      }
    }
    if (_errors != null) {
      for (String input : inputs = field.getInputs()) {
        if (_errors.get(input) == null) continue;
        field.setError(_errors.get(input));
        break;
      }
    }
    field.setOut(_out);
    field.setPageContext(_pageContext);
  }

  public static void printHiddenValues(PageContext pageContext, String ignore) throws IOException {
    HttpServletRequest request = (HttpServletRequest)pageContext.getRequest();
    JspWriter out = pageContext.getOut();
    Map values = (Map)request.getAttribute("a6Values");
    Object[] ignoreFields = null;
    if (ignore != null) {
      ignoreFields = ignore.split(",");
    }
    for (String key : ((Map<String, Object>)values).keySet()) {
      Object value;
      if ("a6Token".equals(key) || ignoreFields != null && ArrayUtil.contains(key, ignoreFields) || (value = values.get(key)) == null) continue;
      out.print("<input type=\"hidden\" name=\"" + key + "\" value=\"" + StringUtil.escapeDoubleQuote(value.toString()) + "\"/>\n");
    }
  }

  protected void printStart() throws IOException {
    _out.print("<form");
    if (_name != null) {
      _out.print(" name=\"" + _name + "\"");
    }
    if (_method != null) {
      _out.print(" method=\"" + _method + "\"");
    }
    if (_action != null) {
      _out.print(" action=\"" + _action + "\"");
    }
    if (_enctype != null) {
      _out.print(" enctype=\"" + _enctype + "\"");
    }
    if (isMobile()) {
      _out.print(" data-ajax=\"false\"");
    }
    _out.print(">\n");
    printToken();
    _out.print("<table class=\"formBox\">\n");
    if (_formHeader != null) {
      _out.print("<tr><td colspan=\"" + numColumns() + "\" class=\"" + CSS_HEADER + "\">" + _formHeader + "</td></tr>\n");
      printBlankLine();
    }
    printErrorHeader();
  }

  protected void printEnd() throws IOException {
    printBlankLine();
    printSubmitLine();
    _out.print("</table>\n");
    _out.print("</form>\n");
    setFocusOnRelevantField();
  }

  private void setFocusOnRelevantField() throws IOException {
    if (isMobile()) {
      return;
    }
    if (_focusField != null) {
      printFocusScript(_focusField);
      return;
    }
    String focusField = null;
    if (hasErrors()) {
      for (Field field : _fields) {
        if (!field.hasError()) continue;
        focusField = field.getFocusFieldName();
        break;
      }
      printFocusScript(focusField);
    }
    else {
      for (Field field : _fields) {
        if (field.getFocusFieldName() == null) continue;
        focusField = field.getFocusFieldName();
        break;
      }
      printFocusScript(focusField);
    }
  }

  public Locale getLocale() {
    return _locale;
  }

  private void printFocusScript(String focusField) throws IOException {
    _out.print("<script>var i=document." + _name + "." + focusField + ";var t=i.value;i.focus();i.value=String.fromCharCode(35);i.value=t</script>");
  }

  protected void printErrorHeader() throws IOException {
    if (!_showErrorHeader) {
      return;
    }
    if (_errors == null) {
      return;
    }
    int numErrors = _errors.size();
    if (numErrors < 1) {
      return;
    }
    _out.print("<tr><td class=\"formErrorHeader\"");
    _out.print(" colspan=\"" + numColumns() + "\">");
    if (numErrors > 1) {
      _out.print(Message.format("com.appilis.core.form.Form.errorHeader.plural", _locale, (Object)numErrors));
    }
    else {
      _out.print(Message.get("com.appilis.core.form.Form.errorHeader.singular", _locale));
    }
    _out.print("</td>");
    _out.print("</tr>\n");
    printBlankLine();
  }

  public void printHelpText(String helpText) throws IOException {
    if (!_showHelpText || helpText == null) {
      return;
    }
    _out.print("<td class=\"formHelp\">");
    _out.print(helpText);
    _out.print("</td>");
  }

  protected void printBlankLine() throws IOException {
    if (_showHelpText) {
      _out.print("<tr><td colspan=\"2\"></td><td class=\"formHelp\"> </td></tr>\n");
    }
    else {
      _out.print("<tr><td colspan=\"2\"></td></tr>\n");
    }
  }

  public void printSectionLine(String sectionLabel) throws IOException {
    printBlankLine();
    _out.print("<tr><td colspan=\"" + numColumns() + "\" class=\"" + CSS_HEADER + "\">" + sectionLabel + "</td></tr>\n");
    printBlankLine();
  }

  protected void printSubmitLine() throws IOException {
    if (isMobile()) {
      if (_cssSubmit != null) {
        _out.print("<tr class=\"formSubmit\">");
      }
      else {
        _out.print("<tr>");
      }
      _out.print("<td>");
      _out.print("<input type=\"submit\" id=\"" + _name + "SubmitButton\" value=\"" + _submitButtonLabel + "\"/>");
      _out.print("</td>");
      _out.print("</tr>\n");
    }
    else {
      if (_cssSubmit != null) {
        _out.print("<tr class=\"formSubmit\">");
      }
      else {
        _out.print("<tr>");
      }
      _out.print("<td></td>");
      _out.print("<td");
      if (_showHelpText) {
        _out.print(" colspan=\"2\"");
      }
      _out.print(">");
      _out.print("<input type=\"submit\" id=\"" + _name + "SubmitButton\" value=\"" + _submitButtonLabel + "\"");
      _out.print(" onclick=\"this.disabled=true;this.form.submit()\"/>");
      _out.print("</td>");
      _out.print("</tr>\n");
    }
  }

  protected void printToken() throws IOException {
    String tokenName = (String)_request.getAttribute("a6TokenName");
    if (tokenName == null) {
      tokenName = "a6Token";
    }
    _out.print("<input type=\"hidden\" name=\"" + tokenName + "\" value=\"" + _session.getAttribute(tokenName) + "\"/>\n");
  }

  protected int numColumns() {
    if (_showHelpText) {
      return 3;
    }
    return 2;
  }

  protected boolean hasErrors() {
    return _errors != null && !_errors.isEmpty();
  }

  public String getName() {
    return _name;
  }

  public void setName(String name) {
    _name = name;
  }

  public String getMethod() {
    return _method;
  }

  public void setMethod(String method) {
    _method = method;
  }

  public String getAction() {
    return _action;
  }

  public void setAction(String action) {
    _action = action;
  }

  public String getEnctype() {
    return _enctype;
  }

  public void setEnctype(String enctype) {
    _enctype = enctype;
  }

  public String getSubmitButtonLabel() {
    return _submitButtonLabel;
  }

  public void setSubmitButtonLabel(String submitButtonLabel) {
    _submitButtonLabel = Message.get(submitButtonLabel, _locale);
  }

  public void setFormHeader(String formHeader) {
    _formHeader = Message.get(formHeader, _locale);
  }

  public boolean getShowRequiredString() {
    return _showRequiredString;
  }

  public void setShowRequiredString(boolean showRequiredString) {
    _showRequiredString = showRequiredString;
  }

  public String getRequiredString() {
    return _requiredString;
  }

  public void setRequiredString(String requiredString) {
    _requiredString = requiredString;
  }

  public int getMode() {
    return _mode;
  }

  public void setMode(int mode) {
    _mode = mode;
  }

  public Map getValues() {
    return _values;
  }

  public Object getValue(String key) {
    if (_values == null) {
      return null;
    }
    return _values.get(key);
  }

  public void setValues(Map values) {
    _values = values;
  }

  public void setValue(String key, Object value) {
    _values.put(key, value);
  }

  public Map getErrors() {
    return _errors;
  }

  public String getError(String field) {
    if (_errors == null) {
      return null;
    }
    return _errors.get(field);
  }

  protected void setModelClass(Class klass) {
    _modelClass = klass;
  }

  public Object getAttribute(String name) {
    return _request.getAttribute(name);
  }

  public String getStringAttribute(String name) {
    Object attribute = getAttribute(name);
    if (attribute == null) {
      return null;
    }
    return attribute.toString();
  }

  public boolean getBooleanAttribute(String name) {
    Object attribute = getAttribute(name);
    return attribute != null && Boolean.parseBoolean(attribute.toString());
  }

  public int getIntParameter(String name, int defaultValue) {
    return NumberUtil.parseIntLenient(_request.getParameter(name), defaultValue);
  }

  public void setErrors(Map errors) {
    _errors = errors;
  }

  public void setShowErrorHeader(boolean showErrorHeader) {
    _showErrorHeader = showErrorHeader;
  }

  public void setCssSubmit(String cssClass) {
    _cssSubmit = cssClass;
  }

  public boolean getShowHelpText() {
    return _showHelpText;
  }

  public void setShowHelpText(boolean showHelpText) {
    _showHelpText = showHelpText;
  }

  public boolean getShowAdvice() {
    return _showAdvice;
  }

  public void setShowAdvice(boolean showAdvice) {
    _showAdvice = showAdvice;
  }

  public boolean isMobile() {
    return _isMobile;
  }

  public String getFocusField() {
    return _focusField;
  }

  public void setFocusField(String focusField) {
    _focusField = focusField;
  }

  public boolean isInsertMode() {
    return _mode == 0 || _mode == 2;
  }

  public boolean isAdminInsertMode() {
    return _mode == 2;
  }

  public boolean isUpdateMode() {
    return _mode == 1 || _mode == 3;
  }

  public boolean isAdminUpdateMode() {
    return _mode == 3;
  }

  public boolean isAdminMode() {
    return _mode == 2 || _mode == 3;
  }

  private String getAttributeLabel(Class klass, Attribute meta, String attribute) {
    String label = meta.label();
    if ("".equals(label)) {
      String className = klass.getName().substring(klass.getName().lastIndexOf(46) + 1);
      className = StringUtil.lowerCaseFirstChar(className);
      label = className + "." + attribute + ".label";
    }
    return label;
  }

  protected HiddenField hidden(String name) {
    HiddenField field = new HiddenField(name);
    add(field);
    return field;
  }

  protected SectionField section(String label) {
    SectionField field = new SectionField(StringUtil.randomString(8), label);
    add(field);
    return field;
  }

  protected YesOrNoField yesOrNo(String name, String label, boolean required) {
    YesOrNoField field = new YesOrNoField(name, label, required);
    add(field);
    return field;
  }

  public Field attribute(String attribute) {
    return attribute(modelClass(), attribute);
  }

  protected Field attribute(Class klass, String attribute) {
    Attribute meta = AnnotationService.getAttribute(klass, attribute);
    switch (meta.type()) {
      case 1: {
        return textArea(klass, attribute);
      }
      case 12: {
        return email(klass, attribute);
      }
      case 2: {
        return checkbox(klass, attribute);
      }
      case 8: {
        return price(klass, attribute);
      }
    }
    return text(klass, attribute);
  }

  protected TextField text(String attribute) {
    return text(modelClass(), attribute);
  }

  protected TextField text(Class klass, String attribute) {
    Attribute meta = AnnotationService.getAttribute(klass, attribute);
    String label = getAttributeLabel(klass, meta, attribute);
    boolean required = meta.required();
    int size = meta.size();
    int maxLength = meta.maxLength();
    TextField field = new TextField(attribute, label, required, size, maxLength);
    add(field);
    return field;
  }

  protected TextField text(String name, String label, boolean required, int size, int maxLength) {
    TextField field = new TextField(name, label, required, size, maxLength);
    add(field);
    return field;
  }

  protected TextField price(String attribute) {
    return price(modelClass(), attribute);
  }

  protected TextField price(Class klass, String attribute) {
    Attribute meta = AnnotationService.getAttribute(klass, attribute);
    return price(attribute, getAttributeLabel(klass, meta, attribute), meta.required(), meta.size(), meta.maxLength());
  }

  protected PriceField price(String name, String label, boolean required, int size, int maxLength) {
    PriceField field = new PriceField(name, label, required, size, maxLength);
    add(field);
    return field;
  }

  protected PasswordField password(String name, String label, boolean required, int size, int maxLength) {
    PasswordField field = new PasswordField(name, label, required, size, maxLength);
    add(field);
    return field;
  }

  protected EmailField email(String attribute) {
    return email(modelClass(), attribute);
  }

  protected EmailField email(Class klass, String attribute) {
    Attribute meta = AnnotationService.getAttribute(klass, attribute);
    EmailField field = new EmailField(attribute, getAttributeLabel(klass, meta, attribute), meta.required(), meta.size(), meta.maxLength());
    add(field);
    return field;
  }

  protected EmailField email(String name, String label, boolean required, int size, int maxLength) {
    EmailField field = new EmailField(name, label, required, size, maxLength);
    add(field);
    return field;
  }

  protected SelectWithCheckboxField selectWithCheckBox(String selectAttribute, String checkboxAttribute) {
    Attribute selectMeta = AnnotationService.getAttribute(modelClass(), selectAttribute);
    Attribute checkboxMeta = AnnotationService.getAttribute(_modelClass, checkboxAttribute);
    String selectLabel = getAttributeLabel(_modelClass, selectMeta, selectAttribute);
    String checkboxLabel = getAttributeLabel(_modelClass, checkboxMeta, checkboxAttribute);
    SelectWithCheckboxField field = new SelectWithCheckboxField(selectAttribute, selectLabel, checkboxAttribute, checkboxLabel, selectMeta.required());
    add(field);
    return field;
  }

  protected SelectField select(String attribute) {
    return select(modelClass(), attribute);
  }

  protected SelectField select(Class klass, String attribute) {
    Attribute meta = AnnotationService.getAttribute(klass, attribute);
    return select(attribute, getAttributeLabel(klass, meta, attribute), meta.required());
  }

  protected SelectField select(String name, String label, boolean required) {
    SelectField field = new SelectField(name, label, required);
    add(field);
    return field;
  }

  protected RadioField radio(String name, String label, boolean required) {
    RadioField field = new RadioField(name, label, required);
    add(field);
    return field;
  }

  protected FileField file(String name, String label, boolean required, int size) {
    setEnctype(ENCTYPE_MULTIPART_FORM_DATA);
    FileField field = new FileField(name, label, required, size);
    add(field);
    return field;
  }

  protected LabelField label(String name, String label) {
    LabelField field = new LabelField(name, label);
    add(field);
    return field;
  }

  protected TextAreaField textArea(String attribute) {
    return textArea(modelClass(), attribute);
  }

  protected TextAreaField textArea(Class klass, String attribute) {
    Attribute meta = AnnotationService.getAttribute(klass, attribute);
    TextAreaField field = new TextAreaField(attribute, getAttributeLabel(klass, meta, attribute), meta.required(), meta.cols(), meta.rows());
    add(field);
    return field;
  }

  protected TextAreaField textArea(String name, String label, boolean required, int cols, int rows) {
    TextAreaField field = new TextAreaField(name, label, required, cols, rows);
    add(field);
    return field;
  }

  protected BlankField blank() {
    BlankField field = new BlankField();
    add(field);
    return field;
  }

  protected CheckboxField checkbox(String attribute) {
    return checkbox(modelClass(), attribute);
  }

  protected CheckboxField checkbox(Class klass, String attribute) {
    Attribute meta = AnnotationService.getAttribute(klass, attribute);
    return checkbox(attribute, getAttributeLabel(klass, meta, attribute), meta.required());
  }

  protected CaptchaField captcha() {
    CaptchaField field = new CaptchaField();
    add(field);
    return field;
  }

  protected CheckboxField checkbox(String name, String label, boolean required) {
    CheckboxField field = new CheckboxField(name, label, required);
    add(field);
    return field;
  }

  private Class modelClass() {
    if (_modelClass != null) {
      return _modelClass;
    }
    Object klass = getAttribute("a6ObjectClass");
    if (klass == null) {
      throw new RuntimeException("You must use the Form.setModelClass() method to specify the model class this Form is referring to.");
    }
    _modelClass = (Class)klass;
    return _modelClass;
  }
}
