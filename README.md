# Code for EPFL wikis : https://wiki.epfl.ch

## Installation

- For the production environment, see : [install/prod/README.md](install/prod/README.md)
- For the workstation environment, see : [install/workstation/README.md](install/workstation/README.md)

## Development

Intellij IDEA is used for the development, you can launch it with:

~~~
/opt/apps/idea/current/bin/idea.sh &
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
