#!/bin/bash
NAME=ROOT
TCDIR=/usr/local/tomcat
WADIR=${TCDIR}/webapps
RES_DIR=${WADIR}/${NAME}/WEB-INF/classes

# what is this ??
if [ ! -f ${WADIR}/${NAME}/META-INF/context.xml ] ; then
  echo '<Context path="/" antiResourceLocking="false" />' > ${WADIR}/${NAME}/META-INF/context.xml
fi

# inject secrets into config files
f=${RES_DIR}/hibernate.cfg.xml
[ -f $f ] || (echo "$f does not exist. Exiting..."; exit 1)
echo "Injecting secrets into $f"
for k in DB_SERVER DB_NAME DB_USERNAME DB_PASSWORD DB_SSL ; do
  v="${!k}"
  echo "  $k -> $v"
  sed -i "s#{{ $k }}#$v#g" $f
done

f=${RES_DIR}/appilis.application.properties
[ -f $f ] || (echo "$f does not exist. Exiting..."; exit 1)
echo "Injecting secrets into $f"
for k in APP_HOSTNAME DOCS_USERNAME DOCS_PASSWORD DOCS_HOST DOCS_PATH KERMIT_PASSWORD GUEST_USERNAME GUEST_PASSWORD TEST_EMAIL ENTRAID_TENANT_ID ENTRAID_CLIENT_ID ENTRAID_CLIENT_SECRET ENTRAID_REDIRECT_URI ENTRAID_BASE_URL EDUID_CLIENT_ID EDUID_CLIENT_SECRET EDUID_REDIRECT_URI EDUID_ISSUER EDUID_AUTHORIZATION_ENDPOINT EDUID_TOKEN_ENDPOINT EDUID_JWKS_URI ; do
  v="${!k}"
  if [ -n "$v" ]; then
    # Utiliser perl pour remplacer en échappant correctement le pattern mais pas la valeur
    # Passer la valeur via l'environnement perl pour éviter les problèmes d'échappement shell
    echo "  $k -> ${v:0:4}..."
    export PERL_VAL="$v"
    perl -i -pe "\$pattern = quotemeta('{{ $k }}'); s/\$pattern/\$ENV{'PERL_VAL'}/g" $f
    unset PERL_VAL
  fi
done

# mkdir -p /srv/tomcat/wiki/logs/
# touch /var/log/tomcat7/catalina.out /srv/tomcat/wiki/logs/polywiki.log
# chown tomcat7: /var/log/tomcat7/catalina.out /srv/tomcat/wiki/logs/polywiki.log
# /etc/init.d/tomcat7 start
# tail -f /var/log/tomcat7/catalina.out /srv/tomcat/wiki/logs/polywiki.log
${TCDIR}/bin/catalina.sh run
