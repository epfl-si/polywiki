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

f=${RES_DIR}/polywiki.application.properties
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

# ---------------------------------------------------------------- OpenTelemetry
# 12-factor: all OTel settings live in the environment (OTEL_*) and are
# consumed natively by the javaagent — no config file to rewrite. This block
# only applies sensible defaults; anything set in the deployment (compose,
# k8s) wins. Setting OTEL_EXPORTER_OTLP_ENDPOINT switches the agent on
# (dev: docker-compose points it at the jaeger service; prod: set it to your
# OTLP collector). Without an endpoint the agent stays off entirely.
export OTEL_SERVICE_NAME="${OTEL_SERVICE_NAME:-polywiki}"
export OTEL_EXPORTER_OTLP_PROTOCOL="${OTEL_EXPORTER_OTLP_PROTOCOL:-grpc}"
export OTEL_TRACES_EXPORTER="${OTEL_TRACES_EXPORTER:-otlp}"
export OTEL_METRICS_EXPORTER="${OTEL_METRICS_EXPORTER:-none}"
export OTEL_LOGS_EXPORTER="${OTEL_LOGS_EXPORTER:-none}"
# Traces must carry the full text of the database queries: disable the query
# sanitizer, which by default replaces literals in the SQL with '?'.
# The legacy name is honored by javaagent 2.x, the new one from 2.27 and in
# 3.0 — setting both keeps the behavior stable across upgrades.
export OTEL_INSTRUMENTATION_COMMON_DB_STATEMENT_SANITIZER_ENABLED="${OTEL_INSTRUMENTATION_COMMON_DB_STATEMENT_SANITIZER_ENABLED:-false}"
export OTEL_INSTRUMENTATION_COMMON_DB_QUERY_SANITIZATION_ENABLED="${OTEL_INSTRUMENTATION_COMMON_DB_QUERY_SANITIZATION_ENABLED:-false}"

AGENT_JAR=/opt/otel-javaagent.jar
if [ -n "${OTEL_EXPORTER_OTLP_ENDPOINT:-}" ] && [ -f "$AGENT_JAR" ]; then
  echo "Enabling the OpenTelemetry javaagent -> $OTEL_EXPORTER_OTLP_ENDPOINT"
  export CATALINA_OPTS="$CATALINA_OPTS -javaagent:$AGENT_JAR"
elif [ -n "${OTEL_EXPORTER_OTLP_ENDPOINT:-}" ]; then
  echo "OpenTelemetry: OTEL_EXPORTER_OTLP_ENDPOINT is set but $AGENT_JAR is missing; tracing stays off."
else
  echo "OpenTelemetry: disabled (OTEL_EXPORTER_OTLP_ENDPOINT not set)."
fi

# mkdir -p /srv/tomcat/wiki/logs/
# touch /var/log/tomcat7/catalina.out /srv/tomcat/wiki/logs/polywiki.log
# chown tomcat7: /var/log/tomcat7/catalina.out /srv/tomcat/wiki/logs/polywiki.log
# /etc/init.d/tomcat7 start
# tail -f /var/log/tomcat7/catalina.out /srv/tomcat/wiki/logs/polywiki.log
${TCDIR}/bin/catalina.sh run
