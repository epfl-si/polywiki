/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2017
 */

package ch.epfl.kis.polywiki.validator;


import java.util.*;

/**
 * WikiAdvancedValidator
 */
public class WikiAdvancedValidator extends Validator
{
  public WikiAdvancedValidator(Object object, Map<String, Object> values, int mode, Locale locale)
  {
    super(object, values, mode, locale);

    attribute("contactEmail");
    email();
    attribute("head");
    attribute("footer");
  }
}