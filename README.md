# Code for EPFL wikis : https://wiki.epfl.ch

## Installation

- For the production environment, see : install/prod/README.md
- For the workstation environment, see : install/workstation/README.md

## Development

Use the github workflow. The "master" branch is what is currently deployed
in production.

## Deployment

From the project root, use the fab command :
~~~
fab prod deploy:version=$version
~~~

Where $version is the current date in ISO format, e.g.

~~~
fab prod deploy:version=2017-05-10
~~~
