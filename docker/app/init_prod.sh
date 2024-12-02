#!/bin/bash

if [ ! -f /var/lib/tomcat8/webapps/ROOT/META-INF/context.xml ] ; then
  echo '<Context path="/" antiResourceLocking="false" />' > ROOT/META-INF/context.xml
fi

mkdir -p /srv/tomcat/wiki/logs/
touch /var/log/tomcat8/catalina.out /srv/tomcat/wiki/logs/polywiki.log
chown tomcat8: /var/log/tomcat8/catalina.out /srv/tomcat/wiki/logs/polywiki.log
/etc/init.d/tomcat8 start
tail -f /var/log/tomcat8/catalina.out /srv/tomcat/wiki/logs/polywiki.log