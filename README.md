# Code for EPFL wikis : https://wiki.epfl.ch

More and possibly more updated infos in the doc directory.

## Installation

- For the production environment, see : [install/prod/README.md](install/prod/README.md)
- For the workstation environment, see : [install/workstation/README.md](install/workstation/README.md)

## Development

### IDE

Intellij IDEA is the used IDE, you can launch it with:

~~~
/opt/apps/idea/current/bin/idea.sh &
~~~

### Building the app

~~~
cd /opt/projects/polywiki
gradle war
~~~

### Launching the tests

~~~
cd /opt/projects/polywiki
gradle test
~~~

### Stopping and starting Tomcat

~~~
sudo service tomcat7 stop
sudo service tomcat7 start
~~~

### Logs

The app log file is located at:

~~~
cat /srv/tomcat/wiki/logs/polywiki.log
~~~

## Deploying the app in production

Use the fab command :
~~~
cd /opt/projects/polywiki
fab prod deploy:version=$version
~~~

Where $version is the current date in ISO format, e.g.

~~~
fab prod deploy:version=2018-09-03
~~~
