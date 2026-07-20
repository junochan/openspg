import hashlib
import importlib.util
import io
import tempfile
import unittest
import zipfile
from pathlib import Path


MODULE_PATH = Path(__file__).with_name("overlay_kb_retrieval.py")


def load_module():
    spec = importlib.util.spec_from_file_location("overlay_kb_retrieval", MODULE_PATH)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


def make_zip(entries):
    output = io.BytesIO()
    with zipfile.ZipFile(output, "w") as archive:
        for name, data in entries.items():
            archive.writestr(name, data)
    return output.getvalue()


class OverlayKBRetrievalTest(unittest.TestCase):
    def test_patch_nested_jar_preserves_existing_entries(self):
        module = load_module()
        source = make_zip(
            {
                "META-INF/MANIFEST.MF": b"Manifest-Version: 1.0\n",
                "example/Keep.class": b"keep",
                "example/Replace.class": b"old",
            }
        )

        result = module.patch_nested_jar(
            source,
            {
                "example/Replace.class": b"new",
                "example/Add.class": b"added",
            },
        )

        with zipfile.ZipFile(io.BytesIO(result)) as archive:
            self.assertEqual(b"keep", archive.read("example/Keep.class"))
            self.assertEqual(b"new", archive.read("example/Replace.class"))
            self.assertEqual(b"added", archive.read("example/Add.class"))
            self.assertEqual(
                b"Manifest-Version: 1.0\n", archive.read("META-INF/MANIFEST.MF")
            )

    def test_patch_outer_jar_preserves_frontend_and_internal_modules(self):
        module = load_module()
        nested_name = "BOOT-INF/lib/server.jar"
        nested = make_zip({"example/Replace.class": b"old"})

        with tempfile.TemporaryDirectory() as directory:
            base = Path(directory) / "base.jar"
            output = Path(directory) / "output.jar"
            with zipfile.ZipFile(base, "w") as archive:
                archive.writestr("BOOT-INF/classes/static/index.html", b"frontend")
                archive.writestr(
                    "BOOT-INF/lib/com.antgroup.openspgapp-api-http-server-0.0.1-SNAPSHOT.jar",
                    b"internal",
                )
                archive.writestr(nested_name, nested)

            module.patch_outer_jar(
                base,
                output,
                {nested_name: {"example/Replace.class": b"new"}},
                expected_static_files=1,
                expected_static_bytes=len(b"frontend"),
                expected_app_modules=1,
                expected_index_sha256=hashlib.sha256(b"frontend").hexdigest(),
            )

            with zipfile.ZipFile(output) as archive:
                self.assertEqual(
                    b"frontend", archive.read("BOOT-INF/classes/static/index.html")
                )
                self.assertEqual(
                    b"internal",
                    archive.read(
                        "BOOT-INF/lib/com.antgroup.openspgapp-api-http-server-0.0.1-SNAPSHOT.jar"
                    ),
                )
                with zipfile.ZipFile(io.BytesIO(archive.read(nested_name))) as nested_archive:
                    self.assertEqual(b"new", nested_archive.read("example/Replace.class"))

    def test_patch_outer_jar_rejects_incomplete_base_runtime(self):
        module = load_module()
        nested_name = "BOOT-INF/lib/server.jar"

        with tempfile.TemporaryDirectory() as directory:
            base = Path(directory) / "base.jar"
            output = Path(directory) / "output.jar"
            with zipfile.ZipFile(base, "w") as archive:
                archive.writestr("BOOT-INF/classes/static/index.html", b"frontend")
                archive.writestr(
                    "BOOT-INF/lib/com.antgroup.openspgapp-api-http-server-0.0.1-SNAPSHOT.jar",
                    b"internal",
                )
                archive.writestr(nested_name, make_zip({"example/Keep.class": b"keep"}))

            with self.assertRaises(RuntimeError):
                module.patch_outer_jar(base, output, {nested_name: {}})


if __name__ == "__main__":
    unittest.main()
