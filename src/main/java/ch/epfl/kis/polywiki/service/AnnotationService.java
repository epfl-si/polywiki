/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.service;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import ch.epfl.kis.polywiki.model.Attribute;

/**
 * The reflection cache over {@link ServiceMeta} and the model
 * {@link Attribute} annotations: one lookup per class, then served from
 * memory. The ControllerMeta reader died with its annotation in the
 * controller ejection. Phase 7 of the Appilis ejection: port of
 * com.appilis.core.service.app.AnnotationService; phase 8 restored the
 * Attribute readers the form/validator base classes need.
 */
public class AnnotationService {

  private static final Map<String, ServiceMeta> _serviceMetaCache = new HashMap<String, ServiceMeta>();
  private static final Map<String, Attribute> _attributeCache = new HashMap<String, Attribute>();

  public static ServiceMeta getServiceMeta(Class klass) {
    ServiceMeta serviceMeta = _serviceMetaCache.get(klass.getName());
    if (serviceMeta != null) {
      return serviceMeta;
    }
    serviceMeta = (ServiceMeta) klass.getAnnotation(ServiceMeta.class);
    _serviceMetaCache.put(klass.getName(), serviceMeta);
    return serviceMeta;
  }

  public static Attribute getAttribute(Class klass, String attribute) {
    Attribute attributeMeta = _attributeCache.get(klass.getName() + "." + attribute);
    if (attributeMeta != null) {
      return attributeMeta;
    }
    try {
      attributeMeta = klass.getDeclaredField("_" + attribute).getAnnotation(Attribute.class);
      _attributeCache.put(klass.getName() + "." + attribute, attributeMeta);
      return attributeMeta;
    }
    catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public static String[] getAttributeNames(Class klass) {
    Field[] fields = klass.getDeclaredFields();
    ArrayList<String> names = new ArrayList<String>();
    for (Field field : fields) {
      String name = field.getName();
      if (name.startsWith("_")) {
        name = name.substring(1);
      }
      names.add(name);
    }
    return names.toArray(new String[names.size()]);
  }

  public static String[] getValidatedAttributeNames(Class klass) {
    Field[] fields = klass.getDeclaredFields();
    ArrayList<String> names = new ArrayList<String>();
    for (Field field : fields) {
      Attribute attribute;
      String name = field.getName();
      if (name.startsWith("_")) {
        name = name.substring(1);
      }
      if ((attribute = getAttribute(klass, name)) == null) continue;
      names.add(name);
    }
    return names.toArray(new String[names.size()]);
  }
}
