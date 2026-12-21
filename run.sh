#!/usr/bin/env bash
# Launch the development build from this repository.
# Uses the repository brewday.cfg, whose version is DEV.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT"

if [[ -n "${JAVA_HOME:-}" && -x "${JAVA_HOME}/bin/java" ]]; then
	JAVA="${JAVA_HOME}/bin/java"
elif command -v java >/dev/null 2>&1; then
	JAVA="$(command -v java)"
else
	echo "Java 21 or newer is required. Set JAVA_HOME or put java on PATH." >&2
	exit 1
fi

if ! command -v ant >/dev/null 2>&1; then
	echo "Apache Ant is required to compile the development build." >&2
	exit 1
fi

ant compile

CP="build/classes"
CP="${CP}:lib/freemarker/freemarker.jar"
CP="${CP}:lib/gson/gson-2.8.6.jar"
CP="${CP}:lib/jgrapht/jgrapht-core-1.5.0.jar"
CP="${CP}:lib/jgrapht/jheaps-0.13.jar"
CP="${CP}:lib/commons-csv/commons-csv-1.8.jar"
CP="${CP}:lib/commons-math/commons-math3-3.6.1.jar"
CP="${CP}:lib/flatlaf/flatlaf-3.5.4.jar"
CP="${CP}:lib/jdatepicker/jdatepicker-2.0.1.jar"

exec "$JAVA" -cp "$CP" mclachlan.brewday.ui.swing.app.SwingApp "$@"
