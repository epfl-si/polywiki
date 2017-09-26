#!/bin/bash

# test if user is root
if [ `id -u` != 0 ]
then
  echo "Please execute this script as root"
  exit
fi

### config

GRADLE_VERSION=3.4.1
GRADLE_DIR=/opt/apps/gradle
PROJECT_DIR=/opt/projects/polywiki

### gradle

# install from the web so we have a more recent version
cd /tmp
wget -N https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-all.zip
sudo mkdir -p $GRADLE_DIR
sudo unzip ./gradle-${GRADLE_VERSION}-all.zip -d /opt/apps/gradle/
sudo ln -sfn /opt/apps/gradle/gradle-${GRADLE_VERSION} /opt/apps/gradle/current
sudo printf "export GRADLE_HOME=/opt/apps/gradle/current\nexport PATH=\$PATH:\$GRADLE_HOME/bin" > /etc/profile.d/gradle.sh
. /etc/profile.d/gradle.sh
rm gradle-${GRADLE_VERSION}-all.zip

### system packages

# this is needed for openjdk-7-jdk
sudo add-apt-repository -y ppa:openjdk-r/ppa
sudo apt update
sudo apt install -y git openjdk-7-jdk apache2 tomcat7 mysql-server augeas-tools fabric chromium-chromedriver make gnupg-agent meld

### java

# set the default version to java 7
sudo rm /etc/alternatives/java
sudo ln -s /usr/lib/jvm/java-7-openjdk-amd64/jre/bin/java /etc/alternatives/java

### blackbox

git clone https://github.com/StackExchange/blackbox.git
cd blackbox
sudo make manual-install

### apache

# copy the config
sudo cp /opt/projects/polywiki/install/workstation/apache/wiki.epfl.ch-selfsigned.key /etc/ssl/private/wiki.epfl.ch-selfsigned.key
sudo cp /opt/projects/polywiki/install/workstation/apache/wiki.epfl.ch-selfsigned.crt /etc/ssl/certs/wiki.epfl.ch-selfsigned.crt
sudo cp /opt/projects/polywiki/install/workstation/apache/ssl-params.conf /etc/apache2/conf-available/ssl-params.conf
sudo cp /opt/projects/polywiki/install/workstation/apache/wiki.epfl.ch.conf /etc/apache2/sites-enabled/wiki.epfl.ch.conf

# add the required modules and configurations
sudo a2enmod proxy proxy_http rewrite ssl headers
sudo a2enconf ssl-params

### tomcat

# logs directory
sudo mkdir -p /srv/tomcat/wiki/logs/
sudo chown -R me.tomcat7 /srv
sudo chmod 770 /srv/tomcat/wiki/logs/

# link the webapps directory
sudo mkdir /opt/webapps
sudo ln -s /opt/projects/polywiki/build/classes/artifacts/polywiki/exploded/polywiki.war /opt/webapps/polywiki
sudo rm -rf /var/lib/tomcat7/webapps/ROOT
sudo ln -s /opt/webapps/polywiki /var/lib/tomcat7/webapps/ROOT

### mysql

# import the initial data
mysql -u root -p < ${PROJECT_DIR}/install/workstation/db/tables.sql
mysql -u root -p < ${PROJECT_DIR}/install/workstation/db/users.sql
mysql polywiki -u root -p < ${PROJECT_DIR}/install/workstation/db/data.sql

### misc

# change the /etc/hosts file
sudo /opt/projects/polywiki/bin/hosts-wiki-dev
