# Code for EPFL wikis : https://wiki.epfl.ch

## Installation

- For the production environment, see : [install/prod/README.md](install/prod/README.md)
- For the workstation environment, see : [install/workstation/README.md](install/workstation/README.md)

## Development

### IDE

Intellij IDEA is the used IDE, you can launch it with:

~~~
/opt/apps/idea/current/bin/idea.sh &
~~~

### Stopping and starting Tomcat

~~~
sudo service tomcat7 stop
sudo service tomcat7 start
~~~

### Logs

The app log file is at:

~~~
cat /srv/tomcat/wiki/logs/polywiki.log
~~~

## Deployment

From the project root, use the fab command :
~~~
fab prod deploy:version=$version
~~~

Where $version is the current date in ISO format, e.g.

~~~
fab prod deploy:version=2018-04-04
~~~
