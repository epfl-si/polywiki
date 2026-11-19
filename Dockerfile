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
ARG WADIR=/usr/local/tomcat/webapps

RUN [ -d ${WADIR}/ROOT ] && mv ${WADIR}/ROOT ${WADIR}/tomcat_ROOT || true
COPY --from=0 ${PROJ}/build/classes/artifacts/${NAME}/exploded/${NAME}.war ${WADIR}/ROOT
COPY ./docker/app/init.sh /init.sh
RUN chmod 755 /*.sh
CMD ["/init.sh"]
