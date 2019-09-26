#!/bin/bash

if [ ! -f /var/lib/tomcat7/webapps/ROOT/META-INF/context.xml ] ; then
  echo '<Context path="/" antiResourceLocking="false" />' > ROOT/META-INF/context.xml
fi

touch /var/log/tomcat7/catalina.out
chown tomcat7: /var/log/tomcat7/catalina.out
/etc/init.d/tomcat7 start
tail -f /var/log/tomcat7/catalina.out