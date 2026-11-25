# Build the polywiki webapp with Gradle.
FROM gradle:7-jdk17
ARG NAME=polywiki
ARG PROJ=/home/gradle/project

# ADD "https://www.random.org/cgi-bin/randbyte?nbytes=10&format=h" /tmp/cachebuster

# NB: with several <src>, COPY merges the *contents* of each source directory into
#     <dest>, so each directory needs its own COPY to preserve the src/main layout.
#     --chown is required: this image runs as the unprivileged `gradle` user, which
#     must own the project dir to be able to create build/ inside it.
COPY --chown=gradle:gradle ./libs ${PROJ}/libs
COPY --chown=gradle:gradle ./src ${PROJ}/src
COPY --chown=gradle:gradle ./build.gradle ${PROJ}/
WORKDIR ${PROJ}
RUN gradle war


# Serve the exploded WAR with Tomcat 10 (jakarta.* namespace).
FROM tomcat:10-jre17
ARG NAME=polywiki
ARG PROJ=/home/gradle/project
ARG TCDIR=/usr/local/tomcat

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
CMD ["/init.sh"]
