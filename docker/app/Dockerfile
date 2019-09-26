# NAME=polywiki docker build -t $NAME . 
# NAME=polywiki docker run -v $PWD:/opt/projects/$NAME -it $NAME 
# NAME=polywiki GRADLE_VERSION=4.9 docker run -v $PWD:/opt/projects/$NAME -it $NAME /bin/bash -c 'cd /opt/projects/$NAME/ && /opt/apps/gradle/gradle-$4.9/bin/gradle war'
FROM ubuntu:16.04

# this is needed for openjdk-7-jdk. The app use Java 7 but the IDE requires Java 8 so we install both versions
RUN set -xe \
  && apt update \
  && apt-get install -y software-properties-common \
  && add-apt-repository -y ppa:openjdk-r/ppa \
  && apt update \
  && apt install -y openjdk-7-jdk openjdk-8-jdk tomcat7 fabric make unzip curl iputils-ping netcat telnet wget 

RUN set -xe \
  && rm /etc/alternatives/java \
  && ln -s /usr/lib/jvm/java-7-openjdk-amd64/jre/bin/java /etc/alternatives/java

ARG NAME=polywiki
ARG SRV_DIR=/srv/tomcat/polywiki

ARG SRC_DIR=${SRV_DIR}/private/${NAME}
ARG GRADLE_VERSION=4.9
ARG GRADLE_DIR=/opt/apps/gradle

RUN set -xe \
  && cd /tmp \
  && wget -N https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-all.zip \
  && mkdir -p $GRADLE_DIR \
  && unzip ./gradle-${GRADLE_VERSION}-all.zip -d ${GRADLE_DIR}/ \
  && printf "export GRADLE_HOME=${GRADLE_DIR}/gradle-${GRADLE_VERSION}\nexport PATH=\$PATH:\$GRADLE_HOME/bin" > /etc/profile.d/gradle.sh \
  && rm gradle-${GRADLE_VERSION}-all.zip

# Init
COPY ./init.sh /init.sh
RUN chmod 755 /*.sh

# RUN mkdir -p /opt/webapps && ln -s ${PROJECT_DIR}/build/classes/artifacts/${NAME}/exploded/${NAME}.war /opt/webapps/${NAME}

RUN mkdir -p /var/lib/tomcat7/webapps && \
    mkdir -p ${SRV_DIR}/logs && chown tomcat7: ${SRV_DIR}/logs && \
    cd /var/lib/tomcat7/webapps && ls -la && \ 
    rm -rf ROOT && \
    ln -s ${SRC_DIR}/build/classes/artifacts/${NAME}/exploded/${NAME}.war ROOT
EXPOSE 8080
EXPOSE 8009

WORKDIR /var/lib/tomcat7/webapps

# RUN apt install -y tomcat7-examples tomcat7-admin

CMD ["/init.sh"]
