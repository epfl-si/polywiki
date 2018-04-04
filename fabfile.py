from fabric.api import *
from fabric.operations import *

def failover():

    env.hosts = ['kis@kissrv124.epfl.ch']
    env.war = "./build/libs/polywiki.war"

def test():

    env.hosts = ['kis@exopgesrv101.epfl.ch']
    env.war = "./build/libs/polywiki.war"

def prod():

    env.hosts = ['kis@kissrv121.epfl.ch', 'kis@kissrv124.epfl.ch']
    env.war = "./build/libs/polywiki.war"


def deploy(version):

    deploy_script = "/home/kis/bin/deploy-wiki.sh"

    put(env.war, '/tmp/polywiki-%s.zip' % version)
    run('unzip /tmp/polywiki-%s.zip -d /srv/tomcat/wiki/private/polywiki-%s' % (version, version))
    run('%s %s' % (deploy_script, version))

