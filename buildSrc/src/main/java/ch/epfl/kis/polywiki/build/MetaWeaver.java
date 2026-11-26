/*
 * (c) All rights reserved. ECOLE POLYTECHNIQUE FEDERALE DE LAUSANNE, Switzerland, VPSI, 2026
 */

package ch.epfl.kis.polywiki.build;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Build-time weaver: re-attaches the (binary-only) Appilis {@code @ControllerMeta}
 * annotation to the compiled controller classes, using {@code routes.tsv} as the
 * single source of truth.
 *
 * <p>Why this exists: the Appilis base controllers
 * ({@code com.appilis.core.mvc.controller.Controller} and friends) resolve their
 * metadata reflectively via {@code meta()}, i.e. the RUNTIME retention annotation
 * must be present on the class at runtime. We nevertheless want the SOURCES free
 * of {@code @ControllerMeta}: the routing/metadata truth lives in
 * {@code src/main/resources/routes.tsv}, which is consumed at build time by this
 * weaver (and at runtime by {@code PolywikiHandlerMapping}). The woven annotation
 * is a temporary shim that dies together with the Appilis base classes.</p>
 *
 * <p>This is the same pattern as the commons-fileupload javax->jakarta build-time
 * transform: a build step patches bytecode because a binary-only dependency
 * dictates an API we do not want in the source tree.</p>
 *
 * <p>The weaver only writes annotation members that routes.tsv actually provides;
 * omitted members fall back to the annotation interface's defaults (identical
 * values to what the sources used to declare). It is idempotent: classes that
 * already carry the annotation are left untouched.</p>
 */
public final class MetaWeaver
{
  private static final String ANNOTATION_DESC = "Lcom/appilis/core/mvc/controller/ControllerMeta;";

  private MetaWeaver()
  {
  }

  /**
   * @param routesTsv   the routes.tsv registry (TAB-separated, '#' comments)
   * @param classesDirs the compiled class directories to weave in place
   */
  public static void weave(Path routesTsv, List<Path> classesDirs) throws IOException
  {
    Map<String, Map<String, String>> routes = readRoutes(routesTsv);

    int woven = 0;

    for (Path classesDir : classesDirs)
    {
      if (!Files.isDirectory(classesDir))
      {
        continue;
      }

      try (Stream<Path> files = Files.walk(classesDir))
      {
        for (Path classFile : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".class"))::iterator)
        {
          byte[] bytes = Files.readAllBytes(classFile);

          ClassReader reader = new ClassReader(bytes);
          String fqcn = reader.getClassName().replace('/', '.');
          Map<String, String> route = routes.get(fqcn);

          if (route == null || hasAnnotation(bytes))
          {
            continue;
          }

          ClassWriter writer = new ClassWriter(reader, 0);
          ClassVisitor visitor = new ClassVisitor(Opcodes.ASM9, writer)
          {
            private boolean _annotationAdded = false;

            @Override
            public void visit(int version, int access, String name, String signature,
                              String superName, String[] interfaces)
            {
              super.visit(version, access, name, signature, superName, interfaces);

              org.objectweb.asm.AnnotationVisitor av = super.visitAnnotation(ANNOTATION_DESC, true);
              weaveMembers(av, route);
              av.visitEnd();
              _annotationAdded = true;
            }
          };

          reader.accept(visitor, 0);
          Files.write(classFile, writer.toByteArray());
          woven++;
        }
      }
    }

    System.out.println("MetaWeaver: wove @ControllerMeta onto " + woven + " class(es) from " + routesTsv.getFileName());
  }

  /** True if the class file already carries the ControllerMeta annotation. */
  private static boolean hasAnnotation(byte[] bytes)
  {
    boolean[] found = new boolean[1];

    new ClassReader(bytes).accept(new ClassVisitor(Opcodes.ASM9)
    {
      @Override
      public org.objectweb.asm.AnnotationVisitor visitAnnotation(String descriptor, boolean visible)
      {
        if (ANNOTATION_DESC.equals(descriptor))
        {
          found[0] = true;
        }
        return null;
      }
    }, 0);

    return found[0];
  }

  /** Write only the members the registry provides; the rest keep their interface defaults. */
  private static void weaveMembers(org.objectweb.asm.AnnotationVisitor av, Map<String, String> route)
  {
    visitString(av, "path", route.get("path"));
    visitString(av, "viewBase", route.get("viewBase"));
    visitString(av, "menu", route.get("menu"));
    visitString(av, "template", route.get("template"));
    visitString(av, "objectType", route.get("objectType"));
    visitString(av, "success", route.get("success"));
    visitString(av, "title", route.get("title"));
    visitString(av, "perm", route.get("perm"));
    visitString(av, "quota", route.get("quota"));

    String navigation = route.get("navigation");
    if (navigation != null && !navigation.isEmpty())
    {
      // annotation array members need visitArray, not visit
      org.objectweb.asm.AnnotationVisitor arrayVisitor = av.visitArray("navigation");

      for (String element : navigation.split("\\|", -1))
      {
        arrayVisitor.visit(null, element);
      }

      arrayVisitor.visitEnd();
    }

    visitClass(av, "service", route.get("service"));
    visitClass(av, "validator", route.get("validator"));
    visitClass(av, "objectClass", route.get("objectClass"));

    visitBoolean(av, "tokenCheck", route.get("tokenCheck"));
    visitBoolean(av, "useMultipleTokens", route.get("useMultipleTokens"));
    visitBoolean(av, "hasPreview", route.get("hasPreview"));

    String mobileSupport = route.get("mobileSupport");
    if (mobileSupport != null && !mobileSupport.isEmpty())
    {
      av.visit("mobileSupport", Integer.parseInt(mobileSupport));
    }
  }

  private static void visitString(org.objectweb.asm.AnnotationVisitor av, String name, String value)
  {
    if (value != null && !value.isEmpty())
    {
      av.visit(name, value);
    }
  }

  private static void visitClass(org.objectweb.asm.AnnotationVisitor av, String name, String fqcn)
  {
    if (fqcn != null && !fqcn.isEmpty())
    {
      av.visit(name, Type.getObjectType(fqcn.replace('.', '/')));
    }
  }

  private static void visitBoolean(org.objectweb.asm.AnnotationVisitor av, String name, String value)
  {
    if (value != null && !value.isEmpty())
    {
      av.visit(name, Boolean.parseBoolean(value));
    }
  }

  /** Parse routes.tsv into {fqcn -> {column -> value}}. */
  static Map<String, Map<String, String>> readRoutes(Path routesTsv) throws IOException
  {
    List<String> columns = new ArrayList<>();
    Map<String, Map<String, String>> routes = new HashMap<>();

    for (String line : Files.readAllLines(routesTsv, StandardCharsets.UTF_8))
    {
      if (line.isBlank() || line.startsWith("#"))
      {
        continue;
      }

      String[] fields = line.split("\t", -1);

      if (columns.isEmpty())
      {
        for (String column : fields)
        {
          columns.add(column.trim());
        }

        if (!"path".equals(columns.get(0)) || !"class".equals(columns.get(1)))
        {
          throw new IOException("routes.tsv: expected the column header line first, got: " + line);
        }

        continue;
      }

      Map<String, String> route = new HashMap<>();

      for (int i = 0; i < columns.size() && i < fields.length; i++)
      {
        route.put(columns.get(i), fields[i]);
      }

      String fqcn = route.get("class");

      if (fqcn == null || fqcn.isEmpty())
      {
        throw new IOException("route row without a class column: " + line);
      }

      routes.put(fqcn, route);
    }

    if (columns.isEmpty())
    {
      throw new IOException("no column header in " + routesTsv);
    }

    return routes;
  }
}
