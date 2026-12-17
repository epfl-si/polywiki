# Build the polywiki webapp with Gradle.
FROM gradle:9.9.3-jdk17-noble
ARG NAME=polywiki
ARG PROJ=/home/gradle/project

# ADD "https://www.random.org/cgi-bin/randbyte?nbytes=10&format=h" /tmp/cachebuster

# NB: with several <src>, COPY merges the *contents* of each source directory into
#     <dest>, so each directory needs its own COPY to preserve the src/main layout.
#     --chown is required: this image runs as the unprivileged `gradle` user, which
#     must own the project dir to be able to create build/ inside it.
COPY --chown=gradle:gradle ./src ${PROJ}/src
COPY --chown=gradle:gradle ./buildSrc ${PROJ}/buildSrc
COPY --chown=gradle:gradle ./build.gradle ${PROJ}/
WORKDIR ${PROJ}
RUN gradle war


# Docker-only build unit as a JAR, to fail fast in a Kubernetes-friendly
# way; see the comment below immediately above `COPY --from=tomcat-lib`.
FROM tomcat:11.0.30-jdk17-temurin AS tomcat-lib
COPY ./docker/app/FailFastOnContextFailure.java /tmp/
RUN javac -cp "$CATALINA_HOME/lib/*:$CATALINA_HOME/bin/tomcat-juli.jar" -d /tmp/classes /tmp/FailFastOnContextFailure.java \
  && jar --create --file /tmp/polywiki-tomcat-failfast.jar -C /tmp/classes .


# Serve the exploded WAR with Tomcat 11 (jakarta.* namespace), pinned exactly
# so upgrades are deliberate (the floating tomcat:10 tag had us riding whatever
# 10.1.x Docker Hub served at build time). The JRE line rides the current LTS:
# the webapp is compiled with target 17 and runs on the 25 runtime.
FROM tomcat:11.0.30-jre25-temurin

# Trim down CVE-prone stuff
RUN apt -qy remove --purge passwd login login.defs mount

ARG NAME=polywiki
ARG PROJ=/home/gradle/project
ARG TCDIR=/usr/local/tomcat

# OpenTelemetry javaagent: zero-code traces for HTTP requests and JDBC
# (including the full text of every SQL query — see docker/app/init.sh and
# docs/opentelemetry.md). Fetched from Maven Central like every other
# dependency of this project, with the SHA-256 pinned so the image stays
# reproducible. When upgrading, bump the version and recompute the hash
# (e.g. `curl -sL <jar-url> | shasum -a 256`); the build fails on mismatch.
ARG OTEL_JAVAAGENT_VERSION=2.33.1
ARG OTEL_JAVAAGENT_SHA256=e43a270df53c6f423e0ab157be9c27ccc01d5dc3232e162fe54777573db2f149
ADD https://repo1.maven.org/maven2/io/opentelemetry/javaagent/opentelemetry-javaagent/${OTEL_JAVAAGENT_VERSION}/opentelemetry-javaagent-${OTEL_JAVAAGENT_VERSION}.jar /opt/otel-javaagent.jar
RUN echo "${OTEL_JAVAAGENT_SHA256}  /opt/otel-javaagent.jar" | sha256sum -c - \
  && chmod 0644 /opt/otel-javaagent.jar

RUN rm -rf ${TCDIR}/webapps/ROOT
COPY --from=0 ${PROJ}/build/classes/artifacts/${NAME}/exploded/${NAME}.war ${TCDIR}/webapps/ROOT
COPY ./docker/app/init.sh /init.sh
RUN chmod 755 /*.sh
# OpenShift's default `restricted-v2` SCC runs this image under an
# arbitrary, non-root UID, but always with the root *group* (gid 0).
# Everything Tomcat must write to at runtime is therefore made
# group-writable, so the app runs out-of-the-box under such a SCC:
# no initContainer, no volume tricks, no anyuid SCC needed.
#   - ${TCDIR}/webapps: /init.sh injects secrets into the exploded WAR,
#   - ${TCDIR}/conf/Catalina: Tomcat creates the "localhost" dir there,
#   - ${TCDIR}/logs, temp & work: Tomcat's runtime scratch directories.
RUN mkdir -p ${TCDIR}/conf/Catalina/localhost \
  && chmod -R g+rwX ${TCDIR}/webapps ${TCDIR}/conf/Catalina ${TCDIR}/logs \
       ${TCDIR}/temp ${TCDIR}/work

# Fail fast if the servlet fails to initialize. The
# `c.e.k.p.tomcat.FailFastOnContextFailure` Java listener complements
# the documented and supported `failCtxIfServletStartFails="true"`
# setting in server.xml (activated a few lines below), which alone
# would leave Tomcat running as as a server of 503s. That's arguably
# better than a server of 404s, which is the default behavior; but not
# good enough for Kubernetes, since we have a deliberately long
# `startupProbe` to handle DB migrations. The Java listener turns the
# `init()`-time failure into a process exit, which Kubernetes will act
# upon immediately.
COPY --from=tomcat-lib /tmp/polywiki-tomcat-failfast.jar ${TCDIR}/lib/
RUN sed -i \
    -e 's#</Host>#  <Listener className="ch.epfl.kis.polywiki.tomcat.FailFastOnContextFailure"/>\n    </Host>#' \
    -e 's#unpackWARs="true" autoDeploy="true">#unpackWARs="true" autoDeploy="true" failCtxIfServletStartFails="true">#' \
    ${TCDIR}/conf/server.xml

CMD ["/init.sh"]
