/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.service;

import java.util.HashMap;
import java.util.Map;

/**
 * The reflection cache over {@link ServiceMeta}: one lookup per class, then
 * served from memory. Phase 7 of the Appilis ejection: port of
 * com.appilis.core.service.app.AnnotationService, trimmed to the
 * ServiceMeta reader - the ControllerMeta and Attribute readers died with
 * their annotations (ControllerMeta in the controller ejection, Attribute
 * with the model port) and had no polywiki callers.
 */
public class AnnotationService {

  private static final Map<String, ServiceMeta> _serviceMetaCache = new HashMap<String, ServiceMeta>();

  public static ServiceMeta getServiceMeta(Class klass) {
    ServiceMeta serviceMeta = _serviceMetaCache.get(klass.getName());
    if (serviceMeta != null) {
      return serviceMeta;
    }
    serviceMeta = (ServiceMeta) klass.getAnnotation(ServiceMeta.class);
    _serviceMetaCache.put(klass.getName(), serviceMeta);
    return serviceMeta;
  }
}
