# Code for EPFL wikis : https://wiki.epfl.ch

More and possibly more updated infos in the doc directory.

## Installation

- For the workstation environment, see: [install/workstation/README.md](install/workstation/README.md)
- For the production environment, see: https://github.com/epfl-si/wiki.ops

## Development

### Building the app

~~~
gradle war
~~~

### Launching the tests

~~~
gradle test --rerun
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
