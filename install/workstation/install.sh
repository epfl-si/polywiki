#!/bin/bash

# This will install the app in /opt/projects

# test if user is root
if [ `id -u` != 0 ]
then
  echo "Please execute this script as root"
  exit
fi

# directories
mkdir /opt/apps
mkdir /opt/projects

# copy the repository in /opt/projects
cp -r $PWD/polywiki /opt/projects

### config

INTELLIJ_VERSION=2018.2.1
GRADLE_VERSION=4.9
GRADLE_DIR=/opt/apps/gradle
PROJECT_DIR=/opt/projects/polywiki

### security note: this is the password for the dev VM, not the production server
debconf-set-selections <<< 'mysql-server mysql-server/root_password password root'
debconf-set-selections <<< 'mysql-server mysql-server/root_password_again password root'

### gradle

# install from the web so we have a more recent version
cd /tmp
wget -N https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-all.zip
mkdir -p $GRADLE_DIR
unzip ./gradle-${GRADLE_VERSION}-all.zip -d /opt/apps/gradle/
ln -sfn /opt/apps/gradle/gradle-${GRADLE_VERSION} /opt/apps/gradle/current
printf "export GRADLE_HOME=/opt/apps/gradle/current\nexport PATH=\$PATH:\$GRADLE_HOME/bin" > /etc/profile.d/gradle.sh
. /etc/profile.d/gradle.sh
rm gradle-${GRADLE_VERSION}-all.zip
ln -s /opt/apps/gradle/current/bin/gradle /usr/bin

### IntelliJ IDEA

mkdir /opt/apps/idea
cd /tmp
wget -N https://download.jetbrains.com/idea/ideaIU-${INTELLIJ_VERSION}.tar.gz
tar -zxf /tmp/ideaIU-${INTELLIJ_VERSION}.tar.gz
mv idea-IU-* /opt/apps/idea
ln -s /opt/apps/idea/idea-IU-* /opt/apps/idea/current

### system packages

# this is needed for openjdk-7-jdk. The app use Java 7 but the IDE requires Java 8 so we install both versions
add-apt-repository -y ppa:openjdk-r/ppa
apt update
apt install -y git openssh-server openjdk-7-jdk openjdk-8-jdk apache2 tomcat7 mysql-server fabric chromium-chromedriver make gnupg-agent vim

### java

# set the default version to java 7
rm /etc/alternatives/java
ln -s /usr/lib/jvm/java-7-openjdk-amd64/jre/bin/java /etc/alternatives/java

### blackbox

cd /opt/apps
git clone https://github.com/StackExchange/blackbox.git
cd blackbox
make copy-install

### apache

# copy the config
cp /opt/projects/polywiki/install/workstation/apache/wiki.epfl.ch-selfsigned.key /etc/ssl/private/wiki.epfl.ch-selfsigned.key
cp /opt/projects/polywiki/install/workstation/apache/wiki.epfl.ch-selfsigned.crt /etc/ssl/certs/wiki.epfl.ch-selfsigned.crt
cp /opt/projects/polywiki/install/workstation/apache/dhparam.pem /etc/ssl/certs/dhparam.pem
cp /opt/projects/polywiki/install/workstation/apache/ssl-params.conf /etc/apache2/conf-available/ssl-params.conf
cp /opt/projects/polywiki/install/workstation/apache/wiki.epfl.ch.conf /etc/apache2/sites-enabled/wiki.epfl.ch.conf

# add the required modules and configurations
a2enmod proxy proxy_http rewrite ssl headers
a2enconf ssl-params

### tomcat

# logs directory
mkdir -p /srv/tomcat/wiki/logs/
chown -R me.tomcat7 /srv
chmod 770 /srv/tomcat/wiki/logs/

# link the webapps directory
mkdir /opt/webapps
ln -s /opt/projects/polywiki/build/classes/artifacts/polywiki/exploded/polywiki.war /opt/webapps/polywiki
rm -rf /var/lib/tomcat7/webapps/ROOT
ln -s /opt/webapps/polywiki /var/lib/tomcat7/webapps/ROOT

### mysql

# import the initial data
mysql -u root -proot < ${PROJECT_DIR}/install/workstation/db/tables.sql
mysql -u root -proot < ${PROJECT_DIR}/install/workstation/db/users.sql
mysql polywiki -u root -proot < ${PROJECT_DIR}/install/workstation/db/data.sql

### misc

# change the /etc/hosts file
echo '127.0.0.1 wiki.epfl.ch' >> /etc/hosts

### app

# decrypt the encrypted files and build the app
cd /opt/projects/polywiki
blackbox_decrypt_all_files
gradle war

# restart apache at the end
service apache2 restart

# permissions

sudo chown -R $USER:$USER /opt/apps
sudo chown -R $USER:$USER /opt/projects
sudo chown -R $USER:$USER /opt/webapps

