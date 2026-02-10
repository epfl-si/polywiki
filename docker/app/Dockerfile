# NAME=polywiki docker build -t $NAME . 
# NAME=polywiki docker run -v $PWD:/opt/projects/$NAME -it $NAME 
# NAME=polywiki GRADLE_VERSION=4.9 docker run -v $PWD:/opt/projects/$NAME -it $NAME /bin/bash -c 'cd /opt/projects/$NAME/ && /opt/apps/gradle/gradle-$4.9/bin/gradle war'

# FROM amazoncorretto:8
# # Installa gradle
# ARG GRADLE_VERSION=4.9
# ARG GRADLE_DIR=/opt/apps/gradle
# RUN set -xe \
#   && cd /tmp \
#   && curl -o gradle-${GRADLE_VERSION}-all.zip https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-all.zip \
#   && mkdir -p $GRADLE_DIR \
#   && unzip ./gradle-${GRADLE_VERSION}-all.zip -d ${GRADLE_DIR}/ \
#   && printf "export GRADLE_HOME=${GRADLE_DIR}/gradle-${GRADLE_VERSION}\nexport PATH=\$PATH:\$GRADLE_HOME/bin" > /etc/profile.d/gradle.sh \
#   && rm gradle-${GRADLE_VERSION}-all.zip

# ------------------------- Attempt 1 => no robot.txt, static in the war archive
# FROM gradle:6-jdk8
# ARG NAME=polywiki
# ARG PROJ=/home/gradle/project
# COPY ./libs ./src ./build.gradle ${PROJ}/
# WORKDIR ${PROJ}
# RUN gradle war

# ------------------------- Attempt 2 => idem
# FROM gradle:6-jdk8
# ARG NAME=polywiki
# ARG PROJ=/home/gradle/project
# COPY ./libs ./src ./build.gradle ${PROJ}/
# WORKDIR ${PROJ}
# COPY ./gradle/gradle-4.9 /opt/apps/gradle/gradle-4.9
# RUN /opt/apps/gradle/gradle-4.9/bin/gradle war

# ------------------------- Attempt 3
# FROM ubuntu:16.04
# ARG NAME=polywiki
# ARG PROJ=/home/gradle/project
# ARG GRADLE_VERSION=4.9
# RUN set -xe \
#   && apt update \
#   && apt-get install -y software-properties-common \
#   && add-apt-repository -y ppa:openjdk-r/ppa \
#   && apt update \
#   && apt install -y openjdk-8-jdk tomcat7 fabric make unzip curl iputils-ping netcat telnet wget 
# RUN set -xe \
#   && rm /etc/alternatives/java \
#   && ln -s /usr/lib/jvm/java-8-openjdk-amd64/jre/bin/java /etc/alternatives/java
# RUN set -xe \
#   && cd /tmp \
#   && wget -N https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-all.zip \
#   && mkdir -p /opt/apps \
#   && unzip ./gradle-${GRADLE_VERSION}-all.zip -d /opt/apps/ \
#   && mv /opt/apps/gradle-${GRADLE_VERSION} /opt/apps/gradle \
#   && rm gradle-${GRADLE_VERSION}-all.zip

# # No, the following line is NOT equivalent to the next three!!!
# # COPY   ./libs ./src ./build.gradle ${PROJ}/
# COPY ./libs ./src ./build.gradle ${PROJ}/libs
# COPY ./src ./build.gradle ${PROJ}/src
# COPY ./build.gradle ${PROJ}/

# WORKDIR ${PROJ}
# RUN mkdir tmp && /opt/apps/gradle/bin/gradle war

# ------------------------- Attempt 4 (1 again now that we have figured out the issue with COPY)
FROM gradle:7-jdk17
ARG NAME=polywiki
ARG PROJ=/home/gradle/project
# No, the following line is NOT equivalent to the next three!!!
# COPY   ./libs ./src ./build.gradle ${PROJ}/
COPY ./tmp/cachebuster /tmp/cachebuster1
COPY ./libs ./src ./build.gradle ${PROJ}/libs
COPY ./src ./build.gradle ${PROJ}/src
COPY ./build.gradle ${PROJ}/
WORKDIR ${PROJ}
RUN gradle war


FROM tomcat:10-jre17
ARG NAME=polywiki
ARG PROJ=/home/gradle/project
ARG WADIR=/usr/local/tomcat/webapps
RUN [ -d ${WADIR}/ROOT ] && mv ${WADIR}/ROOT ${WADIR}/tomcat_ROOT || true 
COPY --from=0 ${PROJ}/build/classes/artifacts/${NAME}/exploded/${NAME}.war ${WADIR}/ROOT
COPY ./docker/app/init.sh /init.sh
RUN chmod 755 /*.sh
CMD ["/init.sh"]
