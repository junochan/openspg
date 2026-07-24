import fcntl
import os
import subprocess
import tempfile
import unittest
from pathlib import Path


SCRIPT = Path(__file__).with_name("local-openspg.sh")
REPO_ROOT = SCRIPT.parents[1]


class LocalOpenSPGScriptTest(unittest.TestCase):
    def run_script_with_runtime(self, command, runtime_dir, extra_env=None):
        env = os.environ.copy()
        env["OPENSPG_RUNTIME_DIR"] = str(runtime_dir)
        env.update(extra_env or {})
        return subprocess.run(
            ["bash", str(SCRIPT), command],
            cwd=REPO_ROOT,
            env=env,
            text=True,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            check=False,
        )

    def run_script(self, command):
        with tempfile.TemporaryDirectory() as runtime_dir:
            return self.run_script_with_runtime(command, runtime_dir)

    def write_fake_docker(self, directory):
        fake_bin = Path(directory) / "bin"
        fake_bin.mkdir()
        docker = fake_bin / "docker"
        docker.write_text(
            """#!/usr/bin/env bash
set -eu
if [[ $1 == image && $2 == inspect ]]; then
  printf '%s\n' "$FAKE_IMAGE_ID"
elif [[ $1 == create ]]; then
  printf 'fake-container\n'
elif [[ $1 == cp ]]; then
  cp "$FAKE_BASE_JAR" "$3"
elif [[ $1 == rm ]]; then
  exit 0
else
  printf 'unsupported fake docker command: %s\n' "$*" >&2
  exit 2
fi
""",
            encoding="utf-8",
        )
        docker.chmod(0o755)
        return fake_bin

    def test_unknown_command_prints_usage(self):
        result = self.run_script("unknown")

        self.assertEqual(2, result.returncode)
        self.assertIn("Usage:", result.stdout)
        self.assertIn("bootstrap", result.stdout)
        self.assertIn("restart", result.stdout)
        self.assertIn("Restart the host Java service without rebuilding", result.stdout)

    def test_default_base_image_is_pinned_by_digest(self):
        script = SCRIPT.read_text(encoding="utf-8")

        self.assertIn("openspg-server@sha256:", script)

    def test_default_local_port_matches_kag_bridge_default(self):
        script = SCRIPT.read_text(encoding="utf-8")

        self.assertIn("PORT=${OPENSPG_LOCAL_PORT:-8887}", script)
        self.assertIn('"--server.port=$PORT"', script)
        self.assertIn('"--schema.uri=http://127.0.0.1:$PORT"', script)

    def test_windows_proxy_command_targets_the_local_port(self):
        script = SCRIPT.read_text(encoding="utf-8")

        self.assertIn("windows-proxy", script)
        self.assertIn("configure_windows_port_proxy()", script)
        self.assertIn("connectport=$PORT", script)
        self.assertIn("listenport=$WINDOWS_PROXY_PORT", script)

    def test_java_version_check_rejects_non_java_8(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            fake_java = root / "java"
            fake_java.write_text(
                "#!/usr/bin/env bash\nprintf 'openjdk version \"17.0.1\"\\n' >&2\n",
                encoding="utf-8",
            )
            fake_java.chmod(0o755)

            result = self.run_script_with_runtime(
                "_verify_java8", directory, {"JAVA_BIN": str(fake_java)}
            )

            self.assertNotEqual(0, result.returncode)
            self.assertIn("java 8", result.stdout.lower())

    def test_bootstrap_runs_a_java_pemja_bridge_probe(self):
        script = SCRIPT.read_text(encoding="utf-8")
        probe = REPO_ROOT / "dev" / "release" / "server" / "PemjaSmoke.java"

        self.assertTrue(probe.is_file())
        self.assertIn("PythonInterpreter", probe.read_text(encoding="utf-8"))
        self.assertIn("run_pemja_smoke", script)

    def test_status_reports_not_running_without_pid(self):
        result = self.run_script("status")

        self.assertEqual(1, result.returncode)
        self.assertIn("not running", result.stdout.lower())

    def test_status_discovers_running_runtime_when_pid_file_is_missing(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            fake_bin = root / "bin"
            fake_bin.mkdir()
            fake_pgrep = fake_bin / "pgrep"
            fake_pgrep.write_text(
                "#!/usr/bin/env bash\n"
                "printf '%s java -jar %s/runtime/openspg-server.jar\\n' "
                "\"$FAKE_RUNTIME_PID\" \"$FAKE_ROOT\"\n",
                encoding="utf-8",
            )
            fake_pgrep.chmod(0o755)
            runtime_dir = root / "runtime"

            result = self.run_script_with_runtime(
                "status",
                runtime_dir,
                {
                    "PATH": f"{fake_bin}:{os.environ['PATH']}",
                    "FAKE_ROOT": str(root),
                    "FAKE_RUNTIME_PID": str(os.getpid()),
                },
            )

            self.assertEqual(0, result.returncode, result.stdout)
            self.assertIn("running", result.stdout.lower())
            self.assertEqual(f"{os.getpid()}\n", (runtime_dir / "openspg.pid").read_text())

    def test_status_reports_running_when_process_is_hidden_but_http_responds(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            fake_bin = root / "bin"
            fake_bin.mkdir()
            fake_pgrep = fake_bin / "pgrep"
            fake_pgrep.write_text("#!/usr/bin/env bash\nexit 1\n", encoding="utf-8")
            fake_pgrep.chmod(0o755)
            fake_curl = fake_bin / "curl"
            fake_curl.write_text("#!/usr/bin/env bash\nexit 0\n", encoding="utf-8")
            fake_curl.chmod(0o755)
            runtime_dir = root / "runtime"
            runtime_dir.mkdir()
            (runtime_dir / "openspg.pid").write_text("123456\n", encoding="utf-8")

            result = self.run_script_with_runtime(
                "status",
                runtime_dir,
                {"PATH": f"{fake_bin}:{os.environ['PATH']}"},
            )

            self.assertEqual(0, result.returncode, result.stdout)
            self.assertIn("running", result.stdout.lower())
            self.assertEqual("123456\n", (runtime_dir / "openspg.pid").read_text())

    def test_start_isolates_scheduler_from_shared_database(self):
        script = SCRIPT.read_text(encoding="utf-8")

        self.assertIn(
            "SCHEDULER_HANDLER_TYPE=${OPENSPG_SCHEDULER_HANDLER_TYPE:-disabled}",
            script,
        )
        self.assertIn(
            "SCHEDULER_METADATA_STORE_TYPE=${OPENSPG_SCHEDULER_METADATA_STORE_TYPE:-local}",
            script,
        )
        self.assertIn('"--scheduler.handler.type=$SCHEDULER_HANDLER_TYPE"', script)
        self.assertIn(
            '"--scheduler.metadata.store.type=$SCHEDULER_METADATA_STORE_TYPE"',
            script,
        )
        self.assertIn("--scheduler.handler.process.period=300", script)

    def test_start_can_enable_python_worker_pool(self):
        script = SCRIPT.read_text(encoding="utf-8")

        self.assertIn(
            "PYTHON_WORKER_ENABLED=${OPENSPG_PYTHON_WORKER_ENABLED:-true}",
            script,
        )
        self.assertIn(
            "PYTHON_WORKER_SIZE=${OPENSPG_PYTHON_WORKER_SIZE:-4}",
            script,
        )
        self.assertIn('"--python.worker.enabled=$PYTHON_WORKER_ENABLED"', script)
        self.assertIn('"--python.worker.size=$PYTHON_WORKER_SIZE"', script)
        self.assertIn('"--python.worker.basePort=$PYTHON_WORKER_BASE_PORT"', script)
        self.assertIn(
            '"--python.worker.invokeTimeoutSeconds=$PYTHON_WORKER_INVOKE_TIMEOUT_SECONDS"',
            script,
        )

    def test_start_can_tune_builder_queue_and_auto_schema(self):
        script = SCRIPT.read_text(encoding="utf-8")

        self.assertIn(
            "BUILDER_AUTO_SCHEMA_ENABLED=${OPENSPG_BUILDER_AUTO_SCHEMA_ENABLED:-false}",
            script,
        )
        self.assertIn(
            "SCHEDULER_MEMORY_TASK_CORE_POOL_SIZE=${OPENSPG_SCHEDULER_MEMORY_TASK_CORE_POOL_SIZE:-4}",
            script,
        )
        self.assertIn(
            "SCHEDULER_STARTUP_RECOVER_UNLOCK_RUNNING_TASKS_ENABLED=${OPENSPG_SCHEDULER_STARTUP_RECOVER_UNLOCK_RUNNING_TASKS_ENABLED:-true}",
            script,
        )
        self.assertIn(
            '"--builder.kag.autoSchema.enabled=$BUILDER_AUTO_SCHEMA_ENABLED"',
            script,
        )
        self.assertIn(
            '"--scheduler.memory.task.corePoolSize=$SCHEDULER_MEMORY_TASK_CORE_POOL_SIZE"',
            script,
        )
        self.assertIn(
            '"--scheduler.startup.recover.unlockRunningTasks.enabled=$SCHEDULER_STARTUP_RECOVER_UNLOCK_RUNNING_TASKS_ENABLED"',
            script,
        )

    def test_start_loads_database_and_storage_settings_from_spring_config_file(self):
        script = SCRIPT.read_text(encoding="utf-8")

        self.assertIn("CONFIG_FILE=", script)
        self.assertIn("--spring.config.additional-location=file:$CONFIG_FILE", script)
        self.assertNotIn("--server.repository.impl.jdbc.host=127.0.0.1", script)
        self.assertNotIn("--server.repository.impl.jdbc.port=3308", script)
        self.assertNotIn("--server.repository.impl.jdbc.password=openspg", script)
        self.assertNotIn("--cloudext.graphstore.url=neo4j://127.0.0.1:7687", script)
        self.assertNotIn("--cloudext.searchengine.url=neo4j://127.0.0.1:7687", script)
        self.assertNotIn("--cloudext.objectstorage.url=minio://127.0.0.1:19000", script)

    def test_start_does_not_require_local_infrastructure_containers(self):
        script = SCRIPT.read_text(encoding="utf-8")

        start_body = script.split("start_server() {", 1)[1].split("\n}", 1)[0]
        self.assertNotIn("ensure_infrastructure", start_body)

    def test_start_does_not_require_base_image_when_runtime_exists(self):
        script = SCRIPT.read_text(encoding="utf-8")

        start_body = script.split("start_server() {", 1)[1].split("\n}", 1)[0]
        self.assertNotIn("verify_image_alignment", start_body)

    def test_restart_reuses_existing_runtime_without_rebuilding(self):
        script = SCRIPT.read_text(encoding="utf-8")

        restart_body = script.split("  restart)\n", 1)[1].split("    ;;", 1)[0]
        self.assertNotIn("build_runtime", restart_body)
        self.assertIn("stop_server", restart_body)
        self.assertIn("start_server", restart_body)

    def test_build_reuses_cached_base_jar_without_local_base_image(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            runtime_dir = root / "runtime"
            base_dir = runtime_dir / "base"
            base_dir.mkdir(parents=True)
            (base_dir / "official-openspg-server.jar").write_bytes(b"cached-base")

            fake_bin = root / "bin"
            fake_bin.mkdir()
            fake_java = fake_bin / "java"
            fake_java.write_text(
                "#!/usr/bin/env bash\nprintf 'java version \"1.8.0_382\"\\n' >&2\n",
                encoding="utf-8",
            )
            fake_java.chmod(0o755)
            fake_mvn = fake_bin / "mvn"
            fake_mvn.write_text(
                """#!/usr/bin/env bash
set -eu
if [[ ${1:-} == -version ]]; then
  printf 'Apache Maven 3.8.8\\nJava version: 1.8.0_382\\n'
  exit 0
fi
printf 'fake mvn package\\n'
""",
                encoding="utf-8",
            )
            fake_mvn.chmod(0o755)
            fake_python3 = fake_bin / "python3"
            fake_python3.write_text(
                """#!/usr/bin/env bash
set -eu
while [[ $# -gt 0 ]]; do
  if [[ $1 == --output-jar ]]; then
    shift
    mkdir -p "$(dirname "$1")"
    printf 'assembled\\n' >"$1"
    exit 0
  fi
  shift
done
exit 2
""",
                encoding="utf-8",
            )
            fake_python3.chmod(0o755)
            fake_docker = fake_bin / "docker"
            fake_docker.write_text(
                "#!/usr/bin/env bash\nprintf 'docker should not be called\\n' >&2\nexit 9\n",
                encoding="utf-8",
            )
            fake_docker.chmod(0o755)

            result = self.run_script_with_runtime(
                "build",
                runtime_dir,
                {"PATH": f"{fake_bin}:{os.environ['PATH']}"},
            )

            self.assertEqual(0, result.returncode, result.stdout)
            self.assertEqual(
                b"cached-base",
                (base_dir / "official-openspg-server.jar").read_bytes(),
            )
            self.assertEqual(
                "assembled\n",
                (runtime_dir / "openspg-server.jar").read_text(),
            )

    def test_default_spring_config_can_be_created_for_local_docker_services(self):
        with tempfile.TemporaryDirectory() as directory:
            runtime_dir = Path(directory)
            result = self.run_script_with_runtime("_ensure_config_file", runtime_dir)

            self.assertEqual(0, result.returncode, result.stdout)
            config_file = runtime_dir / "application-local.properties"
            content = config_file.read_text(encoding="utf-8")
            self.assertIn("server.repository.impl.jdbc.host=127.0.0.1", content)
            self.assertIn("server.repository.impl.jdbc.port=3308", content)
            self.assertIn("cloudext.graphstore.url=tugraph://127.0.0.1:9090", content)
            self.assertIn("accessId=admin", content)
            self.assertIn("accessKey=73@TuGraph", content)
            self.assertIn("cloudext.searchengine.url=qdrant://127.0.0.1:6333", content)
            self.assertIn("cloudext.objectstorage.url=minio://127.0.0.1:19000", content)

    def test_start_detaches_java_into_a_new_session(self):
        script = SCRIPT.read_text(encoding="utf-8")

        self.assertIn('setsid -f "$SCRIPT_DIR/local-openspg.sh" _run', script)
        self.assertNotIn("nohup env", script)

    def test_stop_does_not_kill_an_unrelated_reused_pid(self):
        with tempfile.TemporaryDirectory() as directory:
            runtime_dir = Path(directory)
            sleeper = subprocess.Popen(["sleep", "30"])
            try:
                (runtime_dir / "openspg.pid").write_text(
                    f"{sleeper.pid}\n", encoding="utf-8"
                )

                result = self.run_script_with_runtime("stop", runtime_dir)

                self.assertEqual(0, result.returncode, result.stdout)
                self.assertIsNone(sleeper.poll(), "stop killed an unrelated process")
                self.assertFalse((runtime_dir / "openspg.pid").exists())
            finally:
                if sleeper.poll() is None:
                    sleeper.terminate()
                    sleeper.wait(timeout=5)

    def assert_rejects_concurrent_lifecycle_command(self, command):
        with tempfile.TemporaryDirectory() as directory:
            runtime_dir = Path(directory)
            lock_file = runtime_dir / "openspg.lock"
            lock_file.touch()
            with lock_file.open("w", encoding="utf-8") as lock:
                fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)

                result = self.run_script_with_runtime(command, runtime_dir)

            self.assertNotEqual(0, result.returncode)
            self.assertIn("lifecycle command", result.stdout.lower())

    def test_start_rejects_a_concurrent_lifecycle_command(self):
        self.assert_rejects_concurrent_lifecycle_command("start")

    def test_status_rejects_a_concurrent_lifecycle_command(self):
        self.assert_rejects_concurrent_lifecycle_command("status")

    def test_host_alias_setup_is_idempotent(self):
        with tempfile.TemporaryDirectory() as directory:
            hosts_file = Path(directory) / "hosts"
            hosts_file.write_text(
                "127.0.0.1 localhost # local-openspg-tugraph.invalid\n",
                encoding="utf-8",
            )
            env = os.environ.copy()
            env["OPENSPG_HOSTS_FILE"] = str(hosts_file)
            env["OPENSPG_TUGRAPH_CONTAINER_HOST"] = "local-openspg-tugraph.invalid"

            for _ in range(2):
                result = subprocess.run(
                    ["bash", str(SCRIPT), "_ensure_host_aliases"],
                    cwd=REPO_ROOT,
                    env=env,
                    text=True,
                    stdout=subprocess.PIPE,
                    stderr=subprocess.STDOUT,
                    check=False,
                )
                self.assertEqual(0, result.returncode, result.stdout)

            aliases = [
                line
                for line in hosts_file.read_text(encoding="utf-8").splitlines()
                if "local-openspg-tugraph.invalid" in line
            ]
            self.assertEqual(
                [
                    "127.0.0.1 localhost # local-openspg-tugraph.invalid",
                    "127.0.0.1 local-openspg-tugraph.invalid",
                ],
                aliases,
            )

    def test_host_alias_setup_rejects_a_non_local_mapping(self):
        with tempfile.TemporaryDirectory() as directory:
            hosts_file = Path(directory) / "hosts"
            hosts_file.write_text(
                "192.0.2.10 local-openspg-tugraph.invalid\n", encoding="utf-8"
            )

            result = self.run_script_with_runtime(
                "_ensure_host_aliases",
                directory,
                {
                    "OPENSPG_HOSTS_FILE": str(hosts_file),
                    "OPENSPG_TUGRAPH_CONTAINER_HOST": "local-openspg-tugraph.invalid",
                },
            )

            self.assertNotEqual(0, result.returncode)
            self.assertIn("non-local", result.stdout.lower())
            self.assertEqual(
                "192.0.2.10 local-openspg-tugraph.invalid\n",
                hosts_file.read_text(encoding="utf-8"),
            )

    def test_existing_base_jar_is_reused_without_local_base_image(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            runtime_dir = root / "runtime"
            base_jar = runtime_dir / "base" / "official-openspg-server.jar"
            base_jar.parent.mkdir(parents=True)
            base_jar.write_bytes(b"cached-base")

            fake_bin = root / "bin"
            fake_bin.mkdir()
            fake_docker = fake_bin / "docker"
            fake_docker.write_text(
                "#!/usr/bin/env bash\nprintf 'docker should not be called\\n' >&2\nexit 9\n",
                encoding="utf-8",
            )
            fake_docker.chmod(0o755)
            env = {
                "PATH": f"{fake_bin}:{os.environ['PATH']}",
                "OPENSPG_BASE_IMAGE": "example.invalid/openspg:test",
            }

            result = self.run_script_with_runtime("_ensure_base_jar", runtime_dir, env)

            self.assertEqual(0, result.returncode, result.stdout)
            self.assertEqual(b"cached-base", base_jar.read_bytes())

    def test_runtime_image_alignment_rejects_mixed_artifacts(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            runtime_dir = root / "runtime"
            fake_bin = self.write_fake_docker(root)
            marker_files = [
                runtime_dir / "base" / "official-openspg-server.image-id",
                runtime_dir / "openspg-server.image-id",
                runtime_dir / "python" / ".openspg-server.image-id",
            ]
            for marker in marker_files:
                marker.parent.mkdir(parents=True, exist_ok=True)
                marker.write_text("sha256:image-one\n", encoding="utf-8")
            marker_files[-1].write_text("sha256:image-two\n", encoding="utf-8")
            fake_base = root / "unused.jar"
            fake_base.write_bytes(b"unused")

            result = self.run_script_with_runtime(
                "_verify_image_alignment",
                runtime_dir,
                {
                    "PATH": f"{fake_bin}:{os.environ['PATH']}",
                    "OPENSPG_BASE_IMAGE": "example.invalid/openspg:test",
                    "FAKE_BASE_JAR": str(fake_base),
                    "FAKE_IMAGE_ID": "sha256:image-one",
                },
            )

            self.assertNotEqual(0, result.returncode)
            self.assertIn("image id", result.stdout.lower())


if __name__ == "__main__":
    unittest.main()
