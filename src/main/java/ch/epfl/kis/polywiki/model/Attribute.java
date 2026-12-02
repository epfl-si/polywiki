/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.model;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares the validation and rendering metadata of a model attribute
 * (read by {@link ch.epfl.kis.polywiki.service.AnnotationService} and the
 * form/validator base classes). Phase 8 of the Appilis ejection: faithful
 * port of com.appilis.core.model.Attribute.
 */
@Inherited
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Attribute {

  public int type() default 0;

  public String label() default "";

  public String additionalChars() default "";

  public boolean required() default true;

  public String requiredError() default "";

  public boolean uppercaseFirstChar() default false;

  public boolean clean() default true;

  public boolean startsWithLetter() default false;

  public String startsWith() default "";

  public String regexp() default "";

  public String regexpError() default "";

  public boolean startsWithLetterOrDigit() default false;

  public String startsWithLetterOrDigitError() default "";

  public boolean endsWithLetterOrDigit() default false;

  public String endsWithLetterOrDigitError() default "";

  public boolean lowerCase() default false;

  public boolean removeHtmlTags() default true;

  public int size() default 0;

  public int minLength() default 0;

  public int maxLength() default 0;

  public int maxCaps() default 0;

  public int minWords() default 0;

  public int cols() default 60;

  public int rows() default 10;

  public double doubleMinimum() default 0.0;

  public double doubleMaximum() default 0.0;

  public double doubleExample() default 0.0;

  public int intMinimum() default 0;

  public int intMaximum() default 0;

  public int intExample() default 0;

  public String intEnumKey() default "";

  public String[] allowedValues() default {""};
}
