#!/bin/sh

APP_HOME=$(cd "${0%/*}" && pwd -P)
WRAPPER_DIR="$APP_HOME/gradle/wrapper"
WRAPPER_JAR="$WRAPPER_DIR/gradle-wrapper.jar"
WRAPPER_BASE64="$WRAPPER_JAR.base64"

if [ ! -f "$WRAPPER_JAR" ] && [ -f "$WRAPPER_BASE64" ]; then
  if command -v base64 >/dev/null 2>&1; then
    base64 --decode "$WRAPPER_BASE64" > "$WRAPPER_JAR" || {
      echo "Не удалось декодировать gradle-wrapper.jar с помощью base64." >&2
      rm -f "$WRAPPER_JAR"
      exit 1
    }
  elif command -v python3 >/dev/null 2>&1; then
    python3 - "$WRAPPER_BASE64" "$WRAPPER_JAR" <<'PY'
import base64
import sys
from pathlib import Path

src, dest = Path(sys.argv[1]), Path(sys.argv[2])
dest.write_bytes(base64.b64decode(src.read_text()))
PY
  elif command -v python >/dev/null 2>&1; then
    python - "$WRAPPER_BASE64" "$WRAPPER_JAR" <<'PY'
import base64
import sys
from pathlib import Path

src, dest = Path(sys.argv[1]), Path(sys.argv[2])
dest.write_bytes(base64.b64decode(src.read_text()))
PY
  else
    echo "gradle-wrapper.jar отсутствует и не удалось найти утилиту для декодирования base64." >&2
    echo "Сгенерируйте обертку вручную командой 'gradle wrapper'." >&2
    exit 1
  fi
fi

CLASSPATH="$WRAPPER_JAR"

JAVA_EXEC="${JAVA_HOME:+$JAVA_HOME/bin/}java"
if [ ! -x "$JAVA_EXEC" ]; then
  JAVA_EXEC=$(command -v java)
fi

exec "$JAVA_EXEC" -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
