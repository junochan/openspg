#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)
REPO_ROOT=$(cd "$SCRIPT_DIR/.." && pwd)
RUNTIME_DIR=${OPENSPG_RUNTIME_DIR:-$REPO_ROOT/runtime/local-server}
PORT=${OPENSPG_LOCAL_PORT:-8887}
WINDOWS_PROXY_PORT=${OPENSPG_WINDOWS_PROXY_PORT:-$PORT}
WINDOWS_LISTEN_ADDRESS=${OPENSPG_WINDOWS_LISTEN_ADDRESS:-0.0.0.0}
BASE_IMAGE=${OPENSPG_BASE_IMAGE:-spg-registry.us-west-1.cr.aliyuncs.com/spg/openspg-server@sha256:fe6708deef9ebb8da8da7b1cb643e83b827769a5be8811961311639aa1f2cb88}
BASE_JAR=$RUNTIME_DIR/base/official-openspg-server.jar
BASE_IMAGE_ID_FILE=$RUNTIME_DIR/base/official-openspg-server.image-id
RUNTIME_JAR=$RUNTIME_DIR/openspg-server.jar
RUNTIME_IMAGE_ID_FILE=$RUNTIME_DIR/openspg-server.image-id
PID_FILE=$RUNTIME_DIR/openspg.pid
LOCK_FILE=$RUNTIME_DIR/openspg.lock
LOG_FILE=$RUNTIME_DIR/openspg.log
CONFIG_FILE=${OPENSPG_CONFIG_FILE:-$RUNTIME_DIR/application-local.properties}
ASSEMBLER=$REPO_ROOT/dev/release/server/assemble_local_runtime.py
STATIC_DIR=$REPO_ROOT/server/arks/sofaboot/src/main/resources/static
PYTHON_VERSION=${OPENSPG_PYTHON_VERSION:-3.10.16}
PYENV_BIN=${PYENV_BIN:-$HOME/.pyenv/bin/pyenv}
PYTHON_DIR=$RUNTIME_DIR/python
PYTHON_EXEC=$PYTHON_DIR/bin/python
PYTHON_IMAGE_ID_FILE=$PYTHON_DIR/.openspg-server.image-id
KAG_PUBLIC_VERSION=${OPENSPG_KAG_PUBLIC_VERSION:-0.8.0}
KAG_IMAGE_VERSION=${OPENSPG_KAG_IMAGE_VERSION:-0.8.0.20250703.2020}
PATCH_ROOT=${OPENSPG_PATCH_ROOT:-$REPO_ROOT/../docker-compose/patches}
JAVA_BIN=${JAVA_BIN:-java}
JAVAC_BIN=${JAVAC_BIN:-javac}
MAVEN_BIN=${MAVEN_BIN:-mvn}
PEMJA_SMOKE_SOURCE=$REPO_ROOT/dev/release/server/PemjaSmoke.java
PEMJA_JAVA_JAR=$PYTHON_DIR/pemja-java.jar
PEMJA_SMOKE_CLASSES=$RUNTIME_DIR/pemja-smoke-classes
HOSTS_FILE=${OPENSPG_HOSTS_FILE:-/etc/hosts}
TUGRAPH_CONTAINER_HOST=${OPENSPG_TUGRAPH_CONTAINER_HOST:-release-openspg-tugraph}
SCHEDULER_HANDLER_TYPE=${OPENSPG_SCHEDULER_HANDLER_TYPE:-disabled}
SCHEDULER_METADATA_STORE_TYPE=${OPENSPG_SCHEDULER_METADATA_STORE_TYPE:-local}
PYTHON_WORKER_ENABLED=${OPENSPG_PYTHON_WORKER_ENABLED:-true}
PYTHON_WORKER_HOST=${OPENSPG_PYTHON_WORKER_HOST:-127.0.0.1}
PYTHON_WORKER_BASE_PORT=${OPENSPG_PYTHON_WORKER_BASE_PORT:-19080}
PYTHON_WORKER_SIZE=${OPENSPG_PYTHON_WORKER_SIZE:-4}
PYTHON_WORKER_INVOKE_TIMEOUT_SECONDS=${OPENSPG_PYTHON_WORKER_INVOKE_TIMEOUT_SECONDS:-540}
PYTHON_WORKER_START_TIMEOUT_SECONDS=${OPENSPG_PYTHON_WORKER_START_TIMEOUT_SECONDS:-30}
PYTHON_WORKER_FALLBACK_TO_PEMJA=${OPENSPG_PYTHON_WORKER_FALLBACK_TO_PEMJA:-true}
BUILDER_AUTO_SCHEMA_ENABLED=${OPENSPG_BUILDER_AUTO_SCHEMA_ENABLED:-false}
SCHEDULER_MEMORY_TASK_CORE_POOL_SIZE=${OPENSPG_SCHEDULER_MEMORY_TASK_CORE_POOL_SIZE:-4}
SCHEDULER_MEMORY_TASK_MAX_POOL_SIZE=${OPENSPG_SCHEDULER_MEMORY_TASK_MAX_POOL_SIZE:-4}
SCHEDULER_MEMORY_TASK_QUEUE_CAPACITY=${OPENSPG_SCHEDULER_MEMORY_TASK_QUEUE_CAPACITY:-1000}
SCHEDULER_STARTUP_RECOVER_ENABLED=${OPENSPG_SCHEDULER_STARTUP_RECOVER_ENABLED:-true}
SCHEDULER_STARTUP_RECOVER_UNLOCK_RUNNING_TASKS_ENABLED=${OPENSPG_SCHEDULER_STARTUP_RECOVER_UNLOCK_RUNNING_TASKS_ENABLED:-true}
NO_AUTH_CHECK_WHITELIST=${OPENSPG_NO_AUTH_CHECK_WHITELIST:-'/*;/img/**;/v1/accounts/login;/public/**;/v1/datas/**;/v1/chat/completions/{:\\w+};/v1/app/access_token/{:\\w+};/v1/configs/FEEDBACK_REASON/version/**;/v1/feedback;/api/kb/**'}
WINDOWS_FIREWALL_RULE_NAME=${OPENSPG_WINDOWS_FIREWALL_RULE_NAME:-OpenSPG Local Server $WINDOWS_PROXY_PORT}

usage() {
  cat <<'EOF'
Usage: scripts/local-openspg.sh <command>

Commands:
  bootstrap  Install the pinned local Python, KAG, and Pemja runtime
  build      Package local source modules and assemble the complete runtime Jar
  start      Start the host Java service without rebuilding
  stop       Stop only the host Java service managed by this script
  restart    Rebuild and restart the host Java service
  windows-proxy  Forward a Windows TCP port to the WSL service port
  status     Show host Java service status
  logs       Follow the host Java service log
EOF
}

require_command() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "Required command not found: $1" >&2
    exit 1
  fi
}

resolve_base_image_id() {
  require_command docker
  local image_id
  image_id=$(docker image inspect -f '{{.Id}}' "$BASE_IMAGE" 2>/dev/null || true)
  if [[ -z "$image_id" ]]; then
    echo "Base image is not available locally: $BASE_IMAGE" >&2
    exit 1
  fi
  printf '%s\n' "$image_id"
}

read_marker() {
  local marker=$1
  if [[ -f "$marker" ]]; then
    tr -d '[:space:]' <"$marker"
  fi
}

write_marker() {
  local marker=$1 value=$2 temporary
  temporary="$marker.tmp.$$"
  mkdir -p "$(dirname "$marker")"
  printf '%s\n' "$value" >"$temporary"
  mv "$temporary" "$marker"
}

verify_image_alignment() {
  local image_id marker marker_id
  image_id=$(resolve_base_image_id)
  for marker in "$BASE_IMAGE_ID_FILE" "$RUNTIME_IMAGE_ID_FILE" "$PYTHON_IMAGE_ID_FILE"; do
    marker_id=$(read_marker "$marker")
    if [[ -z "$marker_id" || "$marker_id" != "$image_id" ]]; then
      echo "OpenSPG image ID mismatch for $marker; run bootstrap and build" >&2
      exit 1
    fi
  done
}

base_image_is_available() {
  resolve_base_image_id >/dev/null 2>&1
}

verify_java8() {
  require_command "$JAVA_BIN"
  local version
  version=$("$JAVA_BIN" -version 2>&1 | head -1)
  if [[ "$version" != *'version "1.8.'* ]]; then
    echo "Java 8 is required, got: $version" >&2
    exit 1
  fi
}

verify_maven_java8() {
  local version
  version=$($MAVEN_BIN -version 2>&1)
  if ! grep -q 'Java version: 1\.8\.' <<<"$version"; then
    echo "Maven must run with Java 8" >&2
    exit 1
  fi
}

read_pid() {
  if [[ -f "$PID_FILE" ]]; then
    tr -d '[:space:]' <"$PID_FILE"
  fi
}

discover_runtime_pid() {
  local line pid command_line
  while IFS= read -r line; do
    pid=${line%% *}
    command_line=${line#* }
    if [[ "$pid" =~ ^[0-9]+$ ]] \
      && [[ "$command_line" == java\ * || "$command_line" == */java\ * ]] \
      && [[ "$command_line" == *" -jar $RUNTIME_JAR"* ]] \
      && kill -0 "$pid" 2>/dev/null; then
      printf '%s\n' "$pid"
      return 0
    fi
  done < <(pgrep -af "$RUNTIME_JAR" 2>/dev/null || true)
  return 1
}

process_matches_runtime() {
  local pid=$1 argument
  if [[ ! -r "/proc/$pid/cmdline" ]]; then
    return 1
  fi
  while IFS= read -r -d '' argument; do
    if [[ "$argument" == "$RUNTIME_JAR" ]]; then
      return 0
    fi
  done <"/proc/$pid/cmdline"
  return 1
}

is_running() {
  local pid
  pid=$(read_pid)
  if [[ "$pid" =~ ^[0-9]+$ ]] \
    && kill -0 "$pid" 2>/dev/null \
    && process_matches_runtime "$pid"; then
    return 0
  fi

  pid=$(discover_runtime_pid || true)
  if [[ "$pid" =~ ^[0-9]+$ ]]; then
    mkdir -p "$RUNTIME_DIR"
    printf '%s\n' "$pid" >"$PID_FILE"
    return 0
  fi

  if [[ -f "$PID_FILE" ]]; then
    rm -f "$PID_FILE"
  fi
  return 1
}

acquire_lifecycle_lock() {
  require_command flock
  mkdir -p "$RUNTIME_DIR"
  exec 9>"$LOCK_FILE"
  if ! flock -n 9; then
    echo "Another OpenSPG lifecycle command is already running" >&2
    exit 1
  fi
}

ensure_infrastructure() {
  require_command docker
  local container
  for container in release-openspg-mysql release-openspg-tugraph release-openspg-qdrant release-openspg-minio; do
    if [[ $(docker inspect -f '{{.State.Running}}' "$container" 2>/dev/null || true) != "true" ]]; then
      echo "Required infrastructure container is not running: $container" >&2
      exit 1
    fi
  done
}

ensure_host_aliases() {
  local alias_status
  if awk -v host="$TUGRAPH_CONTAINER_HOST" '
    {
      sub(/[[:space:]]*#.*/, "")
      for (i = 2; i <= NF; i++) {
        if ($i == host) {
          if ($1 == "127.0.0.1") {
            correct = 1
          } else {
            wrong = 1
          }
        }
      }
    }
    END {
      if (wrong) {
        exit 2
      }
      exit(correct ? 0 : 1)
    }
  ' "$HOSTS_FILE"; then
    return
  else
    alias_status=$?
  fi
  if [[ $alias_status -eq 2 ]]; then
    echo "$TUGRAPH_CONTAINER_HOST has a non-local mapping in $HOSTS_FILE" >&2
    exit 1
  fi

  local alias_line="127.0.0.1 $TUGRAPH_CONTAINER_HOST"
  if [[ -w "$HOSTS_FILE" ]]; then
    printf '%s\n' "$alias_line" >>"$HOSTS_FILE"
    return
  fi
  if command -v sudo >/dev/null 2>&1 && sudo -n true >/dev/null 2>&1; then
    printf '%s\n' "$alias_line" | sudo -n tee -a "$HOSTS_FILE" >/dev/null
    return
  fi

  echo "Cannot add '$alias_line' to $HOSTS_FILE; run with writable hosts access" >&2
  exit 1
}

ensure_config_file() {
  if [[ -f "$CONFIG_FILE" ]]; then
    return
  fi
  mkdir -p "$(dirname "$CONFIG_FILE")"
  cat >"$CONFIG_FILE" <<EOF
# Local OpenSPG Spring Boot overrides.
# Edit this file when deploying MySQL, TuGraph, Qdrant, or MinIO on another host.
server.repository.impl.jdbc.host=127.0.0.1
server.repository.impl.jdbc.port=3308
server.repository.impl.jdbc.password=openspg

cloudext.graphstore.url=tugraph://127.0.0.1:9090?accessId=admin&accessKey=73@TuGraph&graphName=default&timeout=30
cloudext.searchengine.url=qdrant://127.0.0.1:6333?scheme=http&collectionPrefix=openspg
cloudext.objectstorage.url=minio://127.0.0.1:19000?accessKey=minio&secretKey=minio@openspg
EOF
}

port_is_listening() {
  ss -ltn "sport = :$PORT" 2>/dev/null | tail -n +2 | grep -q .
}

runtime_http_responds() {
  command -v curl >/dev/null 2>&1 \
    && curl -fsS -I --max-time 2 "http://127.0.0.1:$PORT/" >/dev/null 2>&1
}

resolve_wsl_address() {
  hostname -I | awk '{ print $1 }'
}

configure_windows_port_proxy() {
  if ! command -v netsh.exe >/dev/null 2>&1; then
    echo "netsh.exe is required; run this command from WSL on Windows" >&2
    exit 1
  fi

  local connect_address
  connect_address=$(resolve_wsl_address)
  if [[ -z "$connect_address" ]]; then
    echo "Cannot resolve the current WSL IP address" >&2
    exit 1
  fi

  netsh.exe interface portproxy delete v4tov4 \
    "listenaddress=$WINDOWS_LISTEN_ADDRESS" \
    "listenport=$WINDOWS_PROXY_PORT" >/dev/null 2>&1 || true

  netsh.exe interface portproxy add v4tov4 \
    "listenaddress=$WINDOWS_LISTEN_ADDRESS" \
    "listenport=$WINDOWS_PROXY_PORT" \
    "connectaddress=$connect_address" \
    "connectport=$PORT"

  netsh.exe advfirewall firewall add rule \
    "name=$WINDOWS_FIREWALL_RULE_NAME" \
    dir=in \
    action=allow \
    protocol=TCP \
    "localport=$WINDOWS_PROXY_PORT" >/dev/null 2>&1 || true

  echo "Windows port proxy configured: $WINDOWS_LISTEN_ADDRESS:$WINDOWS_PROXY_PORT -> $connect_address:$PORT"
  netsh.exe interface portproxy show v4tov4
}

ensure_base_jar() {
  local image_id cached_image_id
  image_id=$(resolve_base_image_id)
  cached_image_id=$(read_marker "$BASE_IMAGE_ID_FILE")
  if [[ -f "$BASE_JAR" && "$cached_image_id" == "$image_id" ]]; then
    return
  fi

  mkdir -p "$(dirname "$BASE_JAR")"
  local container="openspg-local-base-$$"
  local temporary="$BASE_JAR.tmp"
  docker create --name "$container" "$BASE_IMAGE" >/dev/null
  trap 'docker rm -f "$container" >/dev/null 2>&1 || true; rm -f "$temporary"' RETURN
  docker cp "$container:/arks-sofaboot-0.0.1-SNAPSHOT-executable.jar" "$temporary" >/dev/null
  mv "$temporary" "$BASE_JAR"
  write_marker "$BASE_IMAGE_ID_FILE" "$image_id"
  docker rm "$container" >/dev/null
  trap - RETURN
}

install_image_kag_code() {
  require_command docker
  local site_packages container image_id
  image_id=$(resolve_base_image_id)
  site_packages=$($PYTHON_EXEC -c 'import site; print(site.getsitepackages()[0])')
  container="openspg-local-kag-$$"
  docker create --name "$container" "$BASE_IMAGE" >/dev/null
  trap 'docker rm -f "$container" >/dev/null 2>&1 || true' RETURN

  rm -rf \
    "$site_packages/kag" \
    "$site_packages/knext" \
    "$site_packages"/openspg_kag-*.dist-info
  docker cp "$container:/home/admin/miniconda3/lib/python3.10/site-packages/kag" \
    "$site_packages/kag" >/dev/null
  docker cp "$container:/home/admin/miniconda3/lib/python3.10/site-packages/knext" \
    "$site_packages/knext" >/dev/null
  docker cp \
    "$container:/home/admin/miniconda3/lib/python3.10/site-packages/openspg_kag-$KAG_IMAGE_VERSION.dist-info" \
    "$site_packages/openspg_kag-$KAG_IMAGE_VERSION.dist-info" >/dev/null
  docker rm "$container" >/dev/null
  trap - RETURN

  if [[ -f "$PATCH_ROOT/kag/builder/component/vectorizer/batch_vectorizer.py" ]]; then
    cp "$PATCH_ROOT/kag/builder/component/vectorizer/batch_vectorizer.py" \
      "$site_packages/kag/builder/component/vectorizer/batch_vectorizer.py"
  fi
  if [[ -f "$PATCH_ROOT/kag/common/vectorize_model/openai_model.py" ]]; then
    cp "$PATCH_ROOT/kag/common/vectorize_model/openai_model.py" \
      "$site_packages/kag/common/vectorize_model/openai_model.py"
  fi
  write_marker "$PYTHON_IMAGE_ID_FILE" "$image_id"
}

run_pemja_smoke() {
  require_command "$JAVAC_BIN"
  require_command unzip
  ensure_base_jar
  if [[ ! -f "$PEMJA_SMOKE_SOURCE" ]]; then
    echo "Pemja Java smoke source is missing: $PEMJA_SMOKE_SOURCE" >&2
    exit 1
  fi

  local entries=() temporary python_home python_paths
  mapfile -t entries < <(
    unzip -Z1 "$BASE_JAR" | awk '/^BOOT-INF\/lib\/pemja-[^/]+\.jar$/ { print }'
  )
  if [[ ${#entries[@]} -ne 1 ]]; then
    echo "Expected one Pemja Java Jar in $BASE_JAR, found ${#entries[@]}" >&2
    exit 1
  fi

  temporary="$PEMJA_JAVA_JAR.tmp.$$"
  trap 'rm -f "$temporary"' RETURN
  unzip -p "$BASE_JAR" "${entries[0]}" >"$temporary"
  mv "$temporary" "$PEMJA_JAVA_JAR"
  trap - RETURN

  rm -rf "$PEMJA_SMOKE_CLASSES"
  mkdir -p "$PEMJA_SMOKE_CLASSES"
  "$JAVAC_BIN" -cp "$PEMJA_JAVA_JAR" -d "$PEMJA_SMOKE_CLASSES" "$PEMJA_SMOKE_SOURCE"
  python_home=$($PYTHON_EXEC -c 'import sys; print(sys.base_prefix)')
  python_paths=$($PYTHON_EXEC -c 'import site; print(site.getsitepackages()[0])')
  env LD_LIBRARY_PATH="$python_home/lib${LD_LIBRARY_PATH:+:$LD_LIBRARY_PATH}" \
    "$JAVA_BIN" -cp "$PEMJA_SMOKE_CLASSES:$PEMJA_JAVA_JAR" \
    PemjaSmoke "$PYTHON_EXEC" "$python_paths"
}

bootstrap() {
  verify_java8
  if [[ ! -x "$PYENV_BIN" ]]; then
    echo "pyenv is required at $PYENV_BIN" >&2
    exit 1
  fi

  PYTHON_CONFIGURE_OPTS="--enable-shared" "$PYENV_BIN" install -s "$PYTHON_VERSION"
  local base_python
  base_python=$($PYENV_BIN prefix "$PYTHON_VERSION")/bin/python
  mkdir -p "$RUNTIME_DIR"
  if [[ ! -x "$PYTHON_EXEC" ]]; then
    "$base_python" -m venv "$PYTHON_DIR"
  fi
  "$PYTHON_EXEC" -m pip install --upgrade pip setuptools wheel
  "$PYTHON_EXEC" -m pip install \
    "pemja==0.4.0" \
    "openspg-kag==$KAG_PUBLIC_VERSION"
  install_image_kag_code

  local python_home
  python_home=$($PYTHON_EXEC -c 'import sys; print(sys.base_prefix)')
  if [[ ! -f "$python_home/lib/libpython3.10.so" ]]; then
    echo "Python runtime does not contain libpython3.10.so; rebuild with --enable-shared" >&2
    exit 1
  fi
  KAG_PROJECT_ID=2 KAG_PROJECT_HOST_ADDR="http://127.0.0.1:$PORT" \
    "$PYTHON_EXEC" -c \
    'import importlib.metadata as m; import kag.bridge.spg_server_bridge; import pemja; print("KAG Python runtime ready", m.version("openspg-kag"), m.version("pemja"))'
  run_pemja_smoke
}

build_runtime() {
  require_command "$MAVEN_BIN"
  require_command python3
  verify_java8
  verify_maven_java8
  ensure_base_jar
  if [[ ! -f "$ASSEMBLER" ]]; then
    echo "Runtime assembler not found: $ASSEMBLER" >&2
    exit 1
  fi

  "$MAVEN_BIN" -B -ntp \
    -pl server/arks/sofaboot -am \
    -DskipTests -Dmaven.test.skip=true -Dspotless.check.skip=true \
    package

  python3 "$ASSEMBLER" \
    --repo-root "$REPO_ROOT" \
    --base-jar "$BASE_JAR" \
    --static-dir "$STATIC_DIR" \
    --output-jar "$RUNTIME_JAR"

  local base_image_id current_image_id
  base_image_id=$(read_marker "$BASE_IMAGE_ID_FILE")
  current_image_id=$(resolve_base_image_id)
  if [[ -z "$base_image_id" || "$base_image_id" != "$current_image_id" ]]; then
    echo "Base image changed during build; run build again" >&2
    exit 1
  fi
  write_marker "$RUNTIME_IMAGE_ID_FILE" "$current_image_id"
}

run_server() {
  local python_home python_paths
  python_home=$($PYTHON_EXEC -c 'import sys; print(sys.base_prefix)')
  python_paths=$($PYTHON_EXEC -c 'import site; print(site.getsitepackages()[0])')
  printf '%s\n' "$BASHPID" >"$PID_FILE"

  exec env \
    LD_LIBRARY_PATH="$python_home/lib${LD_LIBRARY_PATH:+:$LD_LIBRARY_PATH}" \
    "$JAVA_BIN" \
    -Dfile.encoding=UTF-8 \
    "-Xms${OPENSPG_JAVA_XMS:-512m}" \
    "-Xmx${OPENSPG_JAVA_XMX:-4096m}" \
    -jar "$RUNTIME_JAR" \
    "--spring.config.additional-location=file:$CONFIG_FILE" \
    "--server.port=$PORT" \
    "--schema.uri=http://127.0.0.1:$PORT" \
    --builder.model.execute.num=20 \
    "--builder.kag.autoSchema.enabled=$BUILDER_AUTO_SCHEMA_ENABLED" \
    "--scheduler.handler.type=$SCHEDULER_HANDLER_TYPE" \
    "--scheduler.metadata.store.type=$SCHEDULER_METADATA_STORE_TYPE" \
    "--scheduler.memory.task.corePoolSize=$SCHEDULER_MEMORY_TASK_CORE_POOL_SIZE" \
    "--scheduler.memory.task.maxPoolSize=$SCHEDULER_MEMORY_TASK_MAX_POOL_SIZE" \
    "--scheduler.memory.task.queueCapacity=$SCHEDULER_MEMORY_TASK_QUEUE_CAPACITY" \
    "--scheduler.startup.recover.enabled=$SCHEDULER_STARTUP_RECOVER_ENABLED" \
    "--scheduler.startup.recover.unlockRunningTasks.enabled=$SCHEDULER_STARTUP_RECOVER_UNLOCK_RUNNING_TASKS_ENABLED" \
    "--noAuthCheckWhitelist=$NO_AUTH_CHECK_WHITELIST" \
    --scheduler.handler.process.period=300 \
    "--python.exec=$PYTHON_EXEC" \
    "--python.paths=$python_paths/" \
    --python.env=kag. \
    "--python.worker.enabled=$PYTHON_WORKER_ENABLED" \
    "--python.worker.host=$PYTHON_WORKER_HOST" \
    "--python.worker.basePort=$PYTHON_WORKER_BASE_PORT" \
    "--python.worker.size=$PYTHON_WORKER_SIZE" \
    "--python.worker.invokeTimeoutSeconds=$PYTHON_WORKER_INVOKE_TIMEOUT_SECONDS" \
    "--python.worker.startTimeoutSeconds=$PYTHON_WORKER_START_TIMEOUT_SECONDS" \
    "--python.worker.fallbackToPemja=$PYTHON_WORKER_FALLBACK_TO_PEMJA"
}

start_server() {
  if is_running; then
    echo "OpenSPG local server is already running (pid=$(read_pid), port=$PORT)"
    return
  fi
  if [[ ! -f "$RUNTIME_JAR" ]]; then
    echo "Local runtime Jar is missing; run '$0 build' first" >&2
    exit 1
  fi
  if [[ ! -x "$PYTHON_EXEC" ]]; then
    echo "Local Python runtime is missing; run '$0 bootstrap' first" >&2
    exit 1
  fi

  verify_java8
  require_command curl
  require_command setsid
  require_command ss
  ensure_host_aliases
  ensure_config_file
  if port_is_listening; then
    echo "Port $PORT is already in use" >&2
    exit 1
  fi

  mkdir -p "$RUNTIME_DIR"
  rm -f "$PID_FILE"
  setsid -f "$SCRIPT_DIR/local-openspg.sh" _run \
    9>&- </dev/null >"$LOG_FILE" 2>&1

  local attempt
  for attempt in $(seq 1 120); do
    if curl -fsS "http://127.0.0.1:$PORT/" >/dev/null 2>&1; then
      echo "OpenSPG local server started (pid=$(read_pid), url=http://127.0.0.1:$PORT/)"
      return
    fi
    if [[ -f "$PID_FILE" ]] && ! is_running; then
      echo "OpenSPG local server exited during startup" >&2
      tail -80 "$LOG_FILE" >&2 || true
      exit 1
    fi
    sleep 1
  done

  echo "OpenSPG local server did not become ready within 120 seconds" >&2
  tail -80 "$LOG_FILE" >&2 || true
  stop_server
  exit 1
}

restart_server() {
  if base_image_is_available; then
    build_runtime
  else
    if [[ ! -f "$RUNTIME_JAR" ]]; then
      echo "Base image is not available locally and no runtime Jar exists; run '$0 build' first" >&2
      exit 1
    fi
    echo "Base image is not available locally; using existing runtime Jar for restart" >&2
  fi

  stop_server
  start_server
}

stop_server() {
  if ! is_running; then
    echo "OpenSPG local server is not running (port=$PORT)"
    return
  fi
  local pid
  pid=$(read_pid)
  if ! process_matches_runtime "$pid"; then
    rm -f "$PID_FILE"
    echo "OpenSPG local server is not running (port=$PORT)"
    return
  fi
  kill "$pid" 2>/dev/null || true
  local attempt
  for attempt in $(seq 1 30); do
    if ! kill -0 "$pid" 2>/dev/null || ! process_matches_runtime "$pid"; then
      rm -f "$PID_FILE"
      echo "OpenSPG local server stopped"
      return
    fi
    sleep 1
  done
  if process_matches_runtime "$pid"; then
    kill -9 "$pid"
  fi
  rm -f "$PID_FILE"
  echo "OpenSPG local server stopped after forced termination"
}

status_server() {
  local existing_pid
  existing_pid=$(read_pid)
  if is_running; then
    echo "OpenSPG local server is running (pid=$(read_pid), port=$PORT)"
    return 0
  fi
  if runtime_http_responds; then
    if [[ "$existing_pid" =~ ^[0-9]+$ ]]; then
      mkdir -p "$RUNTIME_DIR"
      printf '%s\n' "$existing_pid" >"$PID_FILE"
      echo "OpenSPG local server is running (pid=$existing_pid, port=$PORT)"
    else
      echo "OpenSPG local server is running (pid=unknown, port=$PORT)"
    fi
    return 0
  fi
  echo "OpenSPG local server is not running (port=$PORT)"
  return 1
}

follow_logs() {
  if [[ ! -f "$LOG_FILE" ]]; then
    echo "Log file does not exist: $LOG_FILE" >&2
    exit 1
  fi
  tail -f "$LOG_FILE"
}

command=${1:-}
case "$command" in
  _ensure_base_jar)
    ensure_base_jar
    ;;
  _ensure_host_aliases)
    ensure_host_aliases
    ;;
  _ensure_config_file)
    ensure_config_file
    ;;
  _verify_java8)
    verify_java8
    ;;
  _verify_image_alignment)
    verify_image_alignment
    ;;
  _run)
    run_server
    ;;
  bootstrap)
    acquire_lifecycle_lock
    bootstrap
    ;;
  build)
    acquire_lifecycle_lock
    build_runtime
    ;;
  start)
    acquire_lifecycle_lock
    start_server
    ;;
  stop)
    acquire_lifecycle_lock
    stop_server
    ;;
  restart)
    acquire_lifecycle_lock
    restart_server
    ;;
  windows-proxy)
    configure_windows_port_proxy
    ;;
  status)
    acquire_lifecycle_lock
    status_server
    ;;
  logs)
    follow_logs
    ;;
  *)
    usage
    exit 2
    ;;
esac
