# OpenTelemetry in polywiki

polywiki ships **zero-code tracing** through the OpenTelemetry Java agent
(`/opt/otel-javaagent.jar`, added to Tomcat by `docker/app/init.sh` when it is
switched on). No application code, and no `build.gradle` dependency, is
involved — everything is configured through the environment (12-factor).

## What is traced

- **HTTP**: one server span per request (Tomcat 10 / jakarta.servlet), with
  route, method and status.
- **JDBC**: client spans for every statement executed through the MySQL
  driver, including **the full text of the SQL query** in the `db.statement`
  attribute. The query sanitizer (which would replace literals with `?`) is
  disabled by default in `init.sh` — that is the whole point. **Be mindful
  that SQL therefore carries user data** (page titles, usernames, …) to
  wherever the traces are exported. The `?` that remain in captured
  statements are genuine JDBC bind parameters (values are not logged), not
  sanitizer output.
- **Hibernate 4.2**: `Hibernate Query`, `Session.*` and `Transaction.*`
  spans nest between the HTTP span and the JDBC span.
- **c3p0**: pool activity.

Note on conventions: agent 2.x records the query under the legacy semantic
convention attribute `db.statement`. Agent 3.0 (and/or
`OTEL_SEMCONV_STABILITY_OPT_IN=database`) renames it to `db.query.text`.

## Configuration (12-factor)

`docker/app/init.sh` applies these defaults — anything set in the deployment
environment wins:

| Variable | Default | Meaning |
|---|---|---|
| `OTEL_EXPORTER_OTLP_ENDPOINT` | *(unset)* | **Main switch.** When set, the javaagent is enabled; when unset, it stays off entirely. |
| `OTEL_EXPORTER_OTLP_PROTOCOL` | `grpc` | OTLP transport (pair with the collector port: 4317 gRPC, 4318 HTTP). |
| `OTEL_SERVICE_NAME` | `polywiki` | Service name under which traces appear. |
| `OTEL_TRACES_EXPORTER` | `otlp` | Set to `none` to run the agent without exporting. |
| `OTEL_METRICS_EXPORTER` | `none` | JVM/c3p0 metrics; enable when a collector accepts metrics. |
| `OTEL_LOGS_EXPORTER` | `none` | App logs already go to stderr and are collected by the platform. |
| `OTEL_INSTRUMENTATION_COMMON_DB_STATEMENT_SANITIZER_ENABLED` | `false` | Legacy name (agent ≤ 2.x) for SQL sanitization. |
| `OTEL_INSTRUMENTATION_COMMON_DB_QUERY_SANITIZATION_ENABLED` | `false` | New name (agent ≥ 2.27, 3.0) for SQL sanitization. |

Any other `OTEL_*` variable passes straight through to the agent — see
<https://opentelemetry.io/docs/specs/otel/configuration/sdk-environment-variables/>.

## Local development

`docker-compose.yml` starts a **jaeger all-in-one** and points the app at it
(`OTEL_EXPORTER_OTLP_ENDPOINT=http://jaeger:4317`). After `make up`:

- browse traces at <http://localhost:16686> → service *polywiki*;
- check the app is instrumented: `docker compose logs app | grep otel.javaagent`.

To disable tracing locally, remove the `OTEL_EXPORTER_OTLP_ENDPOINT` line
from the `app` service (the jaeger container can stay).

## Production (OpenShift)

Tracing is **off** until `OTEL_EXPORTER_OTLP_ENDPOINT` is set in
`k8s/polywiki-deployment.yml` (commented block next to `JAVA_OPTS`) — point
it at an OTLP/gRPC collector. The agent costs tens of MB of heap; consider
raising the 1Gi memory limit of the Deployment when enabling it.

## Upgrading the agent

The agent version and its SHA-256 are pinned in the `Dockerfile`:

    ARG OTEL_JAVAAGENT_VERSION=2.33.1
    ARG OTEL_JAVAAGENT_SHA256=…

Bump both together — the artifact comes from Maven Central
(`io.opentelemetry.javaagent:opentelemetry-javaagent`); recompute the hash
with `curl -sL <jar-url> | shasum -a 256`. The build fails on mismatch.
