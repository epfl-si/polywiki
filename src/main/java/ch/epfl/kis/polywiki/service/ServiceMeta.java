/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.service;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The service metadata annotation: declares the business object type a
 * service manages (read at boot by PolywikiRoutes through
 * {@link AnnotationService#getServiceMeta} and cached per controller on
 * {@link ch.epfl.kis.polywiki.system.mvc.controller.Controller}). Phase 7 of
 * the Appilis ejection: faithful port of com.appilis.core.service.ServiceMeta.
 */
@Inherited
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ServiceMeta {

  String objectType() default "";

  Class objectClass() default Object.class;

  Class validator() default Object.class;
}
