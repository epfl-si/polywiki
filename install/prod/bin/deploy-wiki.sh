#!/bin/bash
# check if an argument was given
if [ -z "$1" ]
then
  echo "Please give the version to deploy, e.g. 2015-02-03"
  exit
fi

set -x

CATALINA_BASE=/srv/tomcat/wiki
WEBAPP_DIRECTORY=$CATALINA_BASE/private/polywiki-$1

echo "Deploying $WEBAPP_DIRECTORY"

# check if the webapp is installed
if [ ! -d "$WEBAPP_DIRECTORY" ]
then
 echo "ERROR : $WEBAPP_DIRECTORY is not installed"
 exit
fi

# make sure the permissions are ok
chown -R kis.tomcat-admin $WEBAPP_DIRECTORY
chmod -R 555 $WEBAPP_DIRECTORY

# stop tomcat 
sudo /etc/init.d/tomcat-wiki stop

# cleanup work directory
rm -rf /srv/tomcat/wiki/work/Catalina

# install the webapp
rm -rf $CATALINA_BASE/webapps/ROOT
ln -s $WEBAPP_DIRECTORY $CATALINA_BASE/webapps/ROOT

# start tomcat 
sudo /etc/init.d/tomcat-wiki start
