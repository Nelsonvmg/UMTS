#!/usr/bin/env bash
set -euo pipefail
export CATALINA_HOME="${PWD}/tomee"
export CATALINA_BASE="${PWD}/tomee"
export CATALINA_TMPDIR="/tmp/tomee-temp"
mkdir -p "${CATALINA_TMPDIR}" "${CATALINA_BASE}/logs" "${CATALINA_BASE}/work"

# Initialize H2 MySQL-compatible database from prebuilt image or SQL seed
if [ ! -f "/tmp/umts_db.mv.db" ]; then
  if [ -f "${CATALINA_BASE}/conf/umts_db.mv.db" ]; then
    cp "${CATALINA_BASE}/conf/umts_db.mv.db" "/tmp/umts_db.mv.db"
  else
    java -cp "${CATALINA_HOME}/lib/h2-2.2.224.jar" org.h2.tools.RunScript \
      -url "jdbc:h2:file:/tmp/umts_db;MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE" \
      -user sa -password "" \
      -script "${CATALINA_BASE}/conf/init-umts.sql"
  fi
fi

export CATALINA_OPTS="-Dhttp.port=${PORT:-8080} -Xms128m -Xmx320m -XX:+TieredCompilation -XX:TieredStopAtLevel=1 -Djava.awt.headless=true -Djava.security.egd=file:/dev/./urandom"
exec "${CATALINA_HOME}/bin/catalina.sh" run
