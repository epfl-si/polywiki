#!/bin/bash
# Attempt to replace fab with something more usable without tons of dependencies

set -e
set -u
set -v

PROD_HOSTS="kis@kissrv121.epfl.ch kis@kissrv124.epfl.ch"
STAG_HOSTS="kis@kissrv124.epfl.ch"

die() {
        echo "$*" >&2
        exit 1
}

MYHOSTS=$STAG_HOSTS
VERSION=$(date +%F)
DOUPDATE=no

# command line
while [[ $# -gt 0 ]] ; do
case $1 in
prod*)
	MYHOSTS=$PROD_HOSTS
	;;
stag*)
	MYHOSTS=$STAG_HOSTS
	;;
-u)
	DOUPDATE="yes"
	;;
-v)
  VERSION=$2
  shift 1
  ;;
*)
	die "Unrecognized argument $1";
	shift 1
	;;
esac
shift 1
done

war="./build/libs/polywiki.war"
zip="/tmp/polywiki.zip"
dst="/srv/tomcat/wiki/private/polywiki-${VERSION}"
lnk="/srv/tomcat/wiki/webapps/ROOT"
logrotate_src="deploy/logrotate/polywiki"
logrotate_dst="/tmp/polywiki.logrotate"
for h in $MYHOSTS ; do
	scp $war $h:$zip
	if [ -f "$logrotate_src" ]; then
		scp $logrotate_src $h:$logrotate_dst
	fi
	ssh -A $h <<- __EOF
		set -e
		set -u
		set -v
		if [ -d $dst ] ; then
			if [ "$DOUPDATE" == "yes" ] ; then
				mv $dst ${dst}_\$(date +%s).bkp
			else
				rm $zip
				echo "Destination directory exists and -u option not given"
				exit
			fi
		fi
		unzip $zip -d $dst
		rm $zip

		# The rest is taken from ~/bin/deploy-blog.sh
		chown -R kis.tomcat-admin $dst
		chmod -R 755 $dst

		# Ensure log directory exists before Tomcat writes logs
		sudo mkdir -p /srv/tomcat/wiki/logs
		sudo chown kis.tomcat-admin /srv/tomcat/wiki/logs

		# Install logrotate policy when provided
		if [ -f $logrotate_dst ]; then
			sudo mv $logrotate_dst /etc/logrotate.d/polywiki
			sudo chmod 644 /etc/logrotate.d/polywiki
		fi

		sudo  /etc/init.d/tomcat-wiki stop
		rm $lnk
		ln -s $dst $lnk

		# clean tomcat's work directory
		rm -rf /srv/tomcat/wiki/work/Catalina/localhost/_

		sudo /etc/init.d/tomcat-wiki start

__EOF
done