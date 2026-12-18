#!/bin/sh
# Developer-owned launcher. Runs in the foreground; service managers own process lifecycle.
set -eu
APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$APP_HOME"
if [ -f "$APP_HOME/bin/simple-env.sh" ]; then . "$APP_HOME/bin/simple-env.sh"; fi
JAVA=java
if [ -n "${JAVA_HOME:-}" ]; then JAVA="$JAVA_HOME/bin/java"; fi
# JAVA_OPTS intentionally accepts separate JVM arguments; application arguments remain quoted.
exec "$JAVA" ${JAVA_OPTS:-} -cp "$APP_HOME/config:$APP_HOME/lib/*" org.ikasan.studio.boot.Application "$@"
