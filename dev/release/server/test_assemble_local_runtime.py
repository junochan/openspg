import importlib.util
import io
import json
import stat
import subprocess
import sys
import tempfile
import unittest
import zipfile
from pathlib import Path
from unittest import mock


MODULE_PATH = Path(__file__).with_name("assemble_local_runtime.py")
START_CLASS = "com.antgroup.openspgapp.arks.sofaboot.Application"


def load_module():
    if not MODULE_PATH.exists():
        raise AssertionError(f"implementation is missing: {MODULE_PATH.name}")
    spec = importlib.util.spec_from_file_location("assemble_local_runtime", MODULE_PATH)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


def make_module_jar(coordinate, payload=b"payload"):
    group_id, artifact_id, version = coordinate
    output = io.BytesIO()
    with zipfile.ZipFile(output, "w") as archive:
        archive.writestr(
            f"META-INF/maven/{group_id}/{artifact_id}/pom.properties",
            "\n".join(
                (
                    f"groupId={group_id}",
                    f"artifactId={artifact_id}",
                    f"version={version}",
                    "",
                )
            ),
        )
        archive.writestr("example/Payload.class", payload)
    return output.getvalue()


def make_multi_coordinate_jar(*coordinates):
    output = io.BytesIO()
    with zipfile.ZipFile(output, "w") as archive:
        for group_id, artifact_id, version in coordinates:
            archive.writestr(
                f"META-INF/maven/{group_id}/{artifact_id}/pom.properties",
                "\n".join(
                    (
                        f"groupId={group_id}",
                        f"artifactId={artifact_id}",
                        f"version={version}",
                        "",
                    )
                ),
            )
        archive.writestr("example/Aggregate.class", b"aggregate")
    return output.getvalue()


def make_fat_jar(coordinate):
    output = io.BytesIO(make_module_jar(coordinate, b"fat"))
    with zipfile.ZipFile(output, "a") as archive:
        archive.writestr("BOOT-INF/classes/example/Fat.class", b"fat-class")
    return output.getvalue()


def write_base_jar(
    path,
    libraries,
    *,
    start_class=START_CLASS,
    include_manifest=True,
    include_static_index=True,
    manifest=None,
):
    if manifest is None:
        manifest = (
            "Manifest-Version: 1.0\r\n"
            f"Start-Class: {start_class}\r\n"
            "Main-Class: org.springframework.boot.loader.JarLauncher\r\n"
            "\r\n"
        ).encode()
    with zipfile.ZipFile(path, "w") as archive:
        if include_manifest:
            archive.writestr("META-INF/MANIFEST.MF", manifest)
        archive.writestr("BOOT-INF/classes/example/OfficialOuter.class", b"outer")
        classpath = "".join(f'- "{name}"\n' for name in sorted(libraries))
        archive.writestr("BOOT-INF/classpath.idx", classpath.encode())
        archive.writestr("BOOT-INF/classes/static/legacy/", b"")
        archive.writestr("BOOT-INF/classes/static/legacy/nested/", b"")
        if include_static_index:
            archive.writestr("BOOT-INF/classes/static/index.html", b"old-index")
        archive.writestr("BOOT-INF/classes/static/old-only.js", b"remove-me")
        for name, data in libraries.items():
            archive.writestr(name, data, compress_type=zipfile.ZIP_STORED)
    return manifest


def write_static_tree(root, *, include_index=True):
    root.mkdir(parents=True)
    if include_index:
        (root / "index.html").write_bytes(b"new-index")
    assets = root / "assets"
    assets.mkdir()
    (assets / "app.js").write_bytes(b"new-app")


class AssembleLocalRuntimeTest(unittest.TestCase):
    def test_reads_coordinates_and_discovers_only_regular_target_jars(self):
        module = load_module()
        coordinate = ("com.example", "core", "1.2.3")

        with tempfile.TemporaryDirectory() as directory:
            repo = Path(directory)
            target = repo / "module" / "target"
            target.mkdir(parents=True)
            regular = target / "core-1.2.3.jar"
            regular.write_bytes(make_module_jar(coordinate))
            for classifier in ("executable", "sources", "javadoc", "tests"):
                (target / f"core-1.2.3-{classifier}.jar").write_bytes(
                    make_module_jar(("com.example", f"ignored-{classifier}", "1.2.3"))
                )
            (target / "fat-runtime.jar").write_bytes(
                make_fat_jar(("com.example", "ignored-fat", "1.2.3"))
            )
            outside_target = repo / "module" / "lib" / "outside-target.jar"
            outside_target.parent.mkdir()
            outside_target.write_bytes(
                make_module_jar(("com.example", "ignored-outside-target", "1.2.3"))
            )
            worktree_target = repo / ".worktrees" / "other" / "module" / "target"
            worktree_target.mkdir(parents=True)
            (worktree_target / "core-1.2.3.jar").write_bytes(
                make_module_jar(coordinate, b"worktree-core")
            )

            self.assertEqual({coordinate}, module.read_maven_coordinates(regular))
            self.assertEqual({coordinate: regular}, module.discover_local_modules(repo))

    def test_rejects_local_target_jar_with_multiple_maven_coordinates(self):
        module = load_module()
        with tempfile.TemporaryDirectory() as directory:
            repo = Path(directory)
            target = repo / "module" / "target"
            target.mkdir(parents=True)
            aggregate = target / "aggregate.jar"
            aggregate.write_bytes(
                make_multi_coordinate_jar(
                    ("com.example", "aggregate", "1.0"),
                    ("com.example", "embedded", "1.0"),
                )
            )

            with self.assertRaisesRegex(RuntimeError, "multiple Maven coordinates"):
                module.discover_local_modules(repo)

    def test_replaces_matching_modules_and_preserves_official_runtime_content(self):
        module = load_module()
        core_coordinate = ("com.example", "core", "1.0")
        plugin_coordinate = ("com.example", "plugin", "1.0")
        app_coordinate = ("com.example.app", "accounts", "1.0")
        core_name = "BOOT-INF/lib/official-renamed-module.jar"
        official_only_name = "BOOT-INF/lib/official-only-9.0.jar"
        app_one_name = "BOOT-INF/lib/com.antgroup.openspgapp-accounts-1.0.jar"
        app_two_name = "BOOT-INF/lib/com.antgroup.openspgapp-projects-1.0.jar"
        plugin_name = "BOOT-INF/lib/plugin-1.0.jar"

        official_core = make_module_jar(core_coordinate, b"official-core")
        local_core = make_module_jar(core_coordinate, b"local-core")
        local_plugin = make_module_jar(plugin_coordinate, b"local-plugin")
        official_only = make_module_jar(("third.party", "official-only", "9.0"))
        official_app = make_module_jar(app_coordinate, b"official-app")
        local_app = make_module_jar(app_coordinate, b"local-app-must-not-win")
        official_app_two = make_module_jar(
            ("com.example.app", "projects", "1.0"), b"official-app-two"
        )

        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            repo = root / "repo"
            core_target = repo / "core" / "target"
            plugin_target = repo / "plugin" / "target"
            app_target = repo / "app" / "target"
            core_target.mkdir(parents=True)
            plugin_target.mkdir(parents=True)
            app_target.mkdir(parents=True)
            local_core_path = core_target / "local-build-output.jar"
            local_core_path.write_bytes(local_core)
            local_plugin_path = plugin_target / "plugin-1.0.jar"
            local_plugin_path.write_bytes(local_plugin)
            (app_target / "accounts-1.0.jar").write_bytes(local_app)

            static_dir = root / "static"
            write_static_tree(static_dir)
            base = root / "official.jar"
            output = root / "assembled.jar"
            manifest = write_base_jar(
                base,
                {
                    core_name: official_core,
                    official_only_name: official_only,
                    app_one_name: official_app,
                    app_two_name: official_app_two,
                },
            )
            base.chmod(0o644)

            report = module.assemble_local_runtime(
                repo,
                base,
                static_dir,
                output,
                expected_app_modules=2,
            )

            self.assertTrue(output.is_file())
            self.assertEqual(
                stat.S_IMODE(base.stat().st_mode), stat.S_IMODE(output.stat().st_mode)
            )
            self.assertEqual(
                [core_name], [item["entry"] for item in report["replacedModules"]]
            )
            self.assertEqual(
                [plugin_name], [item["entry"] for item in report["addedModules"]]
            )
            self.assertEqual(core_coordinate, tuple(report["replacedModules"][0]["coordinate"]))
            self.assertEqual(str(local_core_path), report["replacedModules"][0]["localJar"])
            self.assertEqual(plugin_coordinate, tuple(report["addedModules"][0]["coordinate"]))
            self.assertEqual(str(local_plugin_path), report["addedModules"][0]["localJar"])
            self.assertEqual(2, report["inventory"]["openspgappModules"])
            self.assertEqual(2, report["inventory"]["staticFiles"])
            self.assertEqual(START_CLASS, report["inventory"]["startClass"])

            with zipfile.ZipFile(output) as archive:
                self.assertEqual(manifest, archive.read("META-INF/MANIFEST.MF"))
                self.assertEqual(
                    b"outer", archive.read("BOOT-INF/classes/example/OfficialOuter.class")
                )
                self.assertEqual(local_core, archive.read(core_name))
                self.assertEqual(official_only, archive.read(official_only_name))
                self.assertEqual(official_app, archive.read(app_one_name))
                self.assertEqual(official_app_two, archive.read(app_two_name))
                self.assertEqual(local_plugin, archive.read(plugin_name))
                self.assertEqual(zipfile.ZIP_STORED, archive.getinfo(core_name).compress_type)
                self.assertEqual(zipfile.ZIP_STORED, archive.getinfo(plugin_name).compress_type)
                classpath_index = archive.read("BOOT-INF/classpath.idx").decode()
                self.assertIn(f'- "{plugin_name}"', classpath_index)
                self.assertNotIn(
                    "BOOT-INF/classes/static/old-only.js", archive.namelist()
                )
                self.assertNotIn(
                    "BOOT-INF/classes/static/legacy/", archive.namelist()
                )
                self.assertNotIn(
                    "BOOT-INF/classes/static/legacy/nested/", archive.namelist()
                )
                self.assertEqual(
                    b"new-index", archive.read("BOOT-INF/classes/static/index.html")
                )
                self.assertEqual(
                    b"new-app", archive.read("BOOT-INF/classes/static/assets/app.js")
                )

    def test_rejects_matching_official_module_with_multiple_maven_coordinates(self):
        module = load_module()
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            repo, base, static_dir, output = self.make_minimal_fixture(root)
            libraries = self.base_libraries()
            libraries["BOOT-INF/lib/core-1.0.jar"] = make_multi_coordinate_jar(
                ("com.example", "core", "1.0"),
                ("third.party", "embedded", "9.0"),
            )
            write_base_jar(base, libraries)

            with self.assertRaisesRegex(
                RuntimeError, "official module.*multiple Maven coordinates"
            ):
                module.assemble_local_runtime(
                    repo, base, static_dir, output, expected_app_modules=1
                )

    def test_rejects_base_with_wrong_start_class_before_publishing(self):
        module = load_module()
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            repo, base, static_dir, output = self.make_minimal_fixture(root)
            write_base_jar(
                base,
                self.base_libraries(),
                start_class="com.example.WrongApplication",
            )
            output.write_bytes(b"existing-output")

            with self.assertRaisesRegex(RuntimeError, "Start-Class"):
                module.assemble_local_runtime(
                    repo, base, static_dir, output, expected_app_modules=1
                )

            self.assertEqual(b"existing-output", output.read_bytes())

    def test_rejects_start_class_declared_only_in_named_manifest_section(self):
        module = load_module()
        manifest = (
            "Manifest-Version: 1.0\r\n"
            "\r\n"
            "Name: example/NamedSection.class\r\n"
            f"Start-Class: {START_CLASS}\r\n"
            "\r\n"
        ).encode()
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            repo, base, static_dir, output = self.make_minimal_fixture(root)
            write_base_jar(base, self.base_libraries(), manifest=manifest)

            with self.assertRaisesRegex(RuntimeError, "Start-Class"):
                module.assemble_local_runtime(
                    repo, base, static_dir, output, expected_app_modules=1
                )

    def test_named_manifest_section_cannot_override_main_start_class(self):
        module = load_module()
        manifest = (
            "Manifest-Version: 1.0\r\n"
            f"Start-Class: {START_CLASS}\r\n"
            "Main-Class: org.springframework.boot.loader.JarLauncher\r\n"
            "\r\n"
            "Name: example/NamedSection.class\r\n"
            "Start-Class: com.example.WrongApplication\r\n"
            "\r\n"
        ).encode()
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            repo, base, static_dir, output = self.make_minimal_fixture(root)
            write_base_jar(base, self.base_libraries(), manifest=manifest)

            report = module.assemble_local_runtime(
                repo, base, static_dir, output, expected_app_modules=1
            )

            self.assertEqual(START_CLASS, report["inventory"]["startClass"])

    def test_manifest_main_attribute_names_are_case_insensitive(self):
        module = load_module()
        manifest = (
            "manifest-version: 1.0\r\n"
            f"start-class: {START_CLASS}\r\n"
            "main-class: org.springframework.boot.loader.JarLauncher\r\n"
            "\r\n"
        ).encode()
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            repo, base, static_dir, output = self.make_minimal_fixture(root)
            write_base_jar(base, self.base_libraries(), manifest=manifest)

            report = module.assemble_local_runtime(
                repo, base, static_dir, output, expected_app_modules=1
            )

            self.assertEqual(START_CLASS, report["inventory"]["startClass"])

    def test_rejects_base_with_incomplete_openspgapp_inventory(self):
        module = load_module()
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            repo, base, static_dir, output = self.make_minimal_fixture(root)

            with self.assertRaisesRegex(RuntimeError, "openspgapp"):
                module.assemble_local_runtime(
                    repo, base, static_dir, output, expected_app_modules=2
                )

    def test_rejects_base_without_frontend_index(self):
        module = load_module()
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            repo, base, static_dir, output = self.make_minimal_fixture(root)
            write_base_jar(
                base,
                self.base_libraries(),
                include_static_index=False,
            )

            with self.assertRaisesRegex(RuntimeError, "frontend index"):
                module.assemble_local_runtime(
                    repo, base, static_dir, output, expected_app_modules=1
                )

    def test_rejects_signed_base_before_publishing(self):
        module = load_module()
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            repo, base, static_dir, output = self.make_minimal_fixture(root)
            with zipfile.ZipFile(base, "a") as archive:
                archive.writestr("META-INF/OFFICIAL.sF", b"signature")
            output.write_bytes(b"existing-output")

            with self.assertRaisesRegex(RuntimeError, "signature"):
                module.assemble_local_runtime(
                    repo, base, static_dir, output, expected_app_modules=1
                )

            self.assertEqual(b"existing-output", output.read_bytes())

    def test_rejects_static_tree_without_index(self):
        module = load_module()
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            repo, base, static_dir, output = self.make_minimal_fixture(root)
            (static_dir / "index.html").unlink()

            with self.assertRaisesRegex(RuntimeError, "static.*index"):
                module.assemble_local_runtime(
                    repo, base, static_dir, output, expected_app_modules=1
                )

    def test_rejects_runtime_when_no_local_module_matches(self):
        module = load_module()
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            repo, base, static_dir, output = self.make_minimal_fixture(root)
            local_jar = next(repo.glob("**/target/*.jar"))
            local_jar.write_bytes(make_module_jar(("com.example", "unmatched", "1.0")))

            with self.assertRaisesRegex(RuntimeError, "no local modules"):
                module.assemble_local_runtime(
                    repo, base, static_dir, output, expected_app_modules=1
                )

    def test_adds_local_modules_missing_from_the_official_runtime(self):
        module = load_module()
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            repo, base, static_dir, output = self.make_minimal_fixture(root)
            unmatched_target = repo / "unmatched" / "target"
            unmatched_target.mkdir(parents=True)
            (unmatched_target / "unmatched-1.0.jar").write_bytes(
                make_module_jar(("com.example", "unmatched", "1.0"))
            )

            report = module.assemble_local_runtime(
                repo, base, static_dir, output, expected_app_modules=1
            )

            self.assertEqual(
                ["BOOT-INF/lib/unmatched-1.0.jar"],
                [item["entry"] for item in report["addedModules"]],
            )
            with zipfile.ZipFile(output) as archive:
                self.assertIn("BOOT-INF/lib/unmatched-1.0.jar", archive.namelist())
                self.assertIn(
                    '- "BOOT-INF/lib/unmatched-1.0.jar"',
                    archive.read("BOOT-INF/classpath.idx").decode(),
                )

    def test_drops_known_conflicting_runtime_libraries(self):
        module = load_module()
        dropped_name = "BOOT-INF/lib/asm-3.1.jar"
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            repo, base, static_dir, output = self.make_minimal_fixture(root)
            libraries = self.base_libraries()
            libraries[dropped_name] = make_module_jar(("asm", "asm", "3.1"), b"old-asm")
            write_base_jar(base, libraries)

            report = module.assemble_local_runtime(
                repo,
                base,
                static_dir,
                output,
                expected_app_modules=1,
            )

            with zipfile.ZipFile(output) as archive:
                self.assertNotIn(dropped_name, archive.namelist())
                self.assertNotIn(dropped_name, archive.read("BOOT-INF/classpath.idx").decode())
            self.assertIn(dropped_name, report["droppedLibraries"])

    def test_verification_failure_preserves_output_and_removes_temporary_jar(self):
        module = load_module()
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            repo, base, static_dir, output = self.make_minimal_fixture(root)
            output.write_bytes(b"existing-output")
            temporary_paths = []

            def fail_verification(_base, assembled, *_args):
                temporary = Path(assembled)
                self.assertTrue(temporary.is_file())
                temporary_paths.append(temporary)
                raise RuntimeError("forced verification failure")

            with mock.patch.object(
                module, "_verify_runtime", side_effect=fail_verification
            ):
                with self.assertRaisesRegex(RuntimeError, "forced verification"):
                    module.assemble_local_runtime(
                        repo, base, static_dir, output, expected_app_modules=1
                    )

            self.assertEqual(b"existing-output", output.read_bytes())
            self.assertEqual(1, len(temporary_paths))
            self.assertFalse(temporary_paths[0].exists())
            self.assertEqual([], list(output.parent.glob(f".{output.name}.*.tmp")))

    def test_cli_uses_source_static_default_and_outputs_json_inventory(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            repo = root / "repo"
            static_dir = (
                repo / "server" / "arks" / "sofaboot" / "src" / "main" / "resources" / "static"
            )
            repo, base, output = self.make_cli_fixture(root, static_dir)

            result = subprocess.run(
                (
                    sys.executable,
                    str(MODULE_PATH),
                    "--repo-root",
                    str(repo),
                    "--base-jar",
                    str(base),
                    "--output-jar",
                    str(output),
                ),
                check=False,
                capture_output=True,
                text=True,
            )

            self.assertEqual(0, result.returncode, result.stderr)
            report = json.loads(result.stdout)
            self.assertEqual(str(output), report["output"])
            self.assertEqual(12, report["inventory"]["openspgappModules"])
            self.assertEqual(1, len(report["replacedModules"]))

    def test_cli_accepts_explicit_static_dir(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            static_dir = root / "explicit-static"
            repo, base, output = self.make_cli_fixture(root, static_dir)

            result = subprocess.run(
                (
                    sys.executable,
                    str(MODULE_PATH),
                    "--repo-root",
                    str(repo),
                    "--base-jar",
                    str(base),
                    "--static-dir",
                    str(static_dir),
                    "--output-jar",
                    str(output),
                ),
                check=False,
                capture_output=True,
                text=True,
            )

            self.assertEqual(0, result.returncode, result.stderr)
            report = json.loads(result.stdout)
            self.assertEqual(2, report["inventory"]["staticFiles"])
            with zipfile.ZipFile(output) as archive:
                self.assertEqual(
                    b"new-index", archive.read("BOOT-INF/classes/static/index.html")
                )

    def make_cli_fixture(self, root, static_dir):
        libraries = {
            "BOOT-INF/lib/core-1.0.jar": make_module_jar(
                ("com.example", "core", "1.0"), b"official"
            )
        }
        for index in range(12):
            libraries[
                f"BOOT-INF/lib/com.antgroup.openspgapp-module-{index}-1.0.jar"
            ] = make_module_jar(
                ("com.example.app", f"module-{index}", "1.0"), b"app"
            )

        repo = root / "repo"
        target = repo / "module" / "target"
        target.mkdir(parents=True)
        (target / "core-1.0.jar").write_bytes(
            make_module_jar(("com.example", "core", "1.0"), b"local")
        )
        write_static_tree(static_dir)
        base = root / "official.jar"
        output = root / "assembled.jar"
        write_base_jar(base, libraries)
        return repo, base, output

    def make_minimal_fixture(self, root):
        repo = root / "repo"
        target = repo / "module" / "target"
        target.mkdir(parents=True)
        (target / "core-1.0.jar").write_bytes(
            make_module_jar(("com.example", "core", "1.0"), b"local")
        )
        static_dir = root / "static"
        write_static_tree(static_dir)
        base = root / "official.jar"
        write_base_jar(base, self.base_libraries())
        return repo, base, static_dir, root / "assembled.jar"

    def base_libraries(self):
        return {
            "BOOT-INF/lib/core-1.0.jar": make_module_jar(
                ("com.example", "core", "1.0"), b"official"
            ),
            "BOOT-INF/lib/com.antgroup.openspgapp-accounts-1.0.jar": make_module_jar(
                ("com.example.app", "accounts", "1.0"), b"app"
            ),
        }


if __name__ == "__main__":
    unittest.main()
