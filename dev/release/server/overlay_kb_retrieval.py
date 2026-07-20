#!/usr/bin/env python3
"""Overlay KB retrieval classes onto the complete container runtime Jar."""

import argparse
import hashlib
import io
import json
import os
import zipfile
from pathlib import Path


STATIC_PREFIX = "BOOT-INF/classes/static/"
STATIC_INDEX = STATIC_PREFIX + "index.html"
OPENSPGAPP_HTTP_SERVER_PREFIX = (
    "BOOT-INF/lib/com.antgroup.openspgapp-api-http-server-"
)
EXPECTED_STATIC_FILES = 291
EXPECTED_STATIC_BYTES = 31_519_296
EXPECTED_OPENSPGAPP_MODULES = 12
EXPECTED_INDEX_SHA256 = (
    "8a761d476b346e27f7caac5aef78f5c5895007efc2937521f41a8f7456812269"
)

PATCH_LAYOUT = {
    "BOOT-INF/lib/com.antgroup.openspg.server-api-facade-0.0.1-SNAPSHOT.jar": [
        (
            "server/api/facade/target/classes",
            "com/antgroup/openspg/server/api/facade/dto/service/request/KBRetrievalRequest.class",
        ),
        (
            "server/api/facade/target/classes",
            "com/antgroup/openspg/server/api/facade/dto/service/response/KBRetrievalResponse*.class",
        ),
    ],
    "BOOT-INF/lib/com.antgroup.openspg.server-api-http-server-0.0.1-SNAPSHOT.jar": [
        (
            "server/api/http-server/target/classes",
            "com/antgroup/openspg/server/api/http/server/openapi/KBRetrievalController*.class",
        ),
    ],
    "BOOT-INF/lib/biz-service-0.0.1-SNAPSHOT.jar": [
        (
            "server/biz/service/target/classes",
            "com/antgroup/openspg/server/biz/service/KBRetrievalManager.class",
        ),
        (
            "server/biz/service/target/classes",
            "com/antgroup/openspg/server/biz/service/impl/KBRetrievalManagerImpl*.class",
        ),
    ],
    "BOOT-INF/lib/com.antgroup.openspg-common-util-0.0.1-SNAPSHOT.jar": [
        (
            "common/util/target/classes",
            "com/antgroup/openspg/common/util/pemja/PemjaUtils.class",
        ),
        (
            "common/util/target/classes",
            "com/antgroup/openspg/common/util/pemja/model/PemjaConfig.class",
        ),
    ],
}


def patch_nested_jar(source, replacements):
    """Return a nested Jar with selected entries replaced or added."""
    output = io.BytesIO()
    with zipfile.ZipFile(io.BytesIO(source)) as original, zipfile.ZipFile(
        output, "w"
    ) as patched:
        original_names = set(original.namelist())
        for info in original.infolist():
            if info.filename not in replacements:
                patched.writestr(info, original.read(info.filename))
        for name, data in sorted(replacements.items()):
            patched.writestr(name, data, compress_type=zipfile.ZIP_DEFLATED)

    with zipfile.ZipFile(io.BytesIO(output.getvalue())) as verification:
        missing = set(replacements) - set(verification.namelist())
        if missing:
            raise RuntimeError(f"nested Jar patch is missing entries: {sorted(missing)}")
        for name, data in replacements.items():
            if verification.read(name) != data:
                raise RuntimeError(f"nested Jar patch differs for {name}")
        preserved = original_names - set(replacements)
        if not preserved.issubset(set(verification.namelist())):
            raise RuntimeError("nested Jar patch removed existing entries")
    return output.getvalue()


def patch_outer_jar(
    base_jar,
    output_jar,
    nested_replacements,
    *,
    expected_static_files=EXPECTED_STATIC_FILES,
    expected_static_bytes=EXPECTED_STATIC_BYTES,
    expected_app_modules=EXPECTED_OPENSPGAPP_MODULES,
    expected_index_sha256=EXPECTED_INDEX_SHA256,
):
    """Patch nested module Jars while preserving every other outer Jar entry."""
    base_jar = Path(base_jar)
    output_jar = Path(output_jar)
    output_jar.parent.mkdir(parents=True, exist_ok=True)
    temporary = output_jar.with_name(output_jar.name + ".tmp")

    with zipfile.ZipFile(base_jar) as original:
        names = set(original.namelist())
        missing_nested = set(nested_replacements) - names
        if missing_nested:
            raise RuntimeError(
                f"base runtime is missing nested Jars: {sorted(missing_nested)}"
            )
        if STATIC_INDEX not in names:
            raise RuntimeError("base runtime does not contain the OpenSPG frontend index")
        if not any(name.startswith(OPENSPGAPP_HTTP_SERVER_PREFIX) for name in names):
            raise RuntimeError("base runtime does not contain openspgapp HTTP modules")

        static_names = {
            name
            for name in names
            if name.startswith(STATIC_PREFIX) and not name.endswith("/")
        }
        app_names = {name for name in names if "openspgapp-" in name}
        static_bytes = sum(len(original.read(name)) for name in static_names)
        index_sha256 = hashlib.sha256(original.read(STATIC_INDEX)).hexdigest()
        if len(static_names) != expected_static_files:
            raise RuntimeError(
                "base runtime frontend file count differs: "
                f"expected {expected_static_files}, got {len(static_names)}"
            )
        if static_bytes != expected_static_bytes:
            raise RuntimeError(
                "base runtime frontend byte count differs: "
                f"expected {expected_static_bytes}, got {static_bytes}"
            )
        if len(app_names) != expected_app_modules:
            raise RuntimeError(
                "base runtime openspgapp module count differs: "
                f"expected {expected_app_modules}, got {len(app_names)}"
            )
        if index_sha256 != expected_index_sha256:
            raise RuntimeError(
                "base runtime frontend index hash differs: "
                f"expected {expected_index_sha256}, got {index_sha256}"
            )

        with zipfile.ZipFile(temporary, "w") as patched:
            for info in original.infolist():
                data = original.read(info.filename)
                replacements = nested_replacements.get(info.filename)
                if replacements is not None:
                    data = patch_nested_jar(data, replacements)
                patched.writestr(info, data)

    with zipfile.ZipFile(temporary) as verification:
        output_names = set(verification.namelist())
        output_static = {
            name
            for name in output_names
            if name.startswith(STATIC_PREFIX) and not name.endswith("/")
        }
        output_apps = {name for name in output_names if "openspgapp-" in name}
        output_static_bytes = sum(len(verification.read(name)) for name in output_static)
        output_index_sha256 = hashlib.sha256(verification.read(STATIC_INDEX)).hexdigest()
        if output_static != static_names:
            raise RuntimeError("outer Jar patch changed the frontend resource inventory")
        if output_apps != app_names:
            raise RuntimeError("outer Jar patch changed the openspgapp module inventory")
        if output_static_bytes != static_bytes:
            raise RuntimeError("outer Jar patch changed the frontend resource bytes")
        if output_index_sha256 != index_sha256:
            raise RuntimeError("outer Jar patch changed the frontend index")

    os.replace(temporary, output_jar)


def collect_replacements(repo_root):
    repo_root = Path(repo_root)
    result = {}
    for nested_jar, sources in PATCH_LAYOUT.items():
        entries = {}
        for root_name, pattern in sources:
            root = repo_root / root_name
            matches = sorted(root.glob(pattern))
            if not matches:
                raise RuntimeError(f"compiled classes not found: {root_name}/{pattern}")
            for path in matches:
                entries[path.relative_to(root).as_posix()] = path.read_bytes()
        result[nested_jar] = entries
    return result


def inventory(jar_path):
    with zipfile.ZipFile(jar_path) as archive:
        names = archive.namelist()
        static_names = [
            name
            for name in names
            if name.startswith(STATIC_PREFIX) and not name.endswith("/")
        ]
        return {
            "staticFiles": len(static_names),
            "staticBytes": sum(len(archive.read(name)) for name in static_names),
            "indexSha256": hashlib.sha256(archive.read(STATIC_INDEX)).hexdigest(),
            "openspgappModules": sum(
                name.startswith("BOOT-INF/lib/")
                and "openspgapp-" in name
                and name.endswith(".jar")
                for name in names
            ),
            "size": Path(jar_path).stat().st_size,
        }


def parse_args():
    parser = argparse.ArgumentParser()
    default_repo = Path(__file__).resolve().parents[3]
    parser.add_argument("--repo-root", type=Path, default=default_repo)
    parser.add_argument("--base-jar", type=Path, required=True)
    parser.add_argument("--output-jar", type=Path, required=True)
    return parser.parse_args()


def main():
    args = parse_args()
    replacements = collect_replacements(args.repo_root)
    patch_outer_jar(args.base_jar, args.output_jar, replacements)
    print(
        json.dumps(
            {
                "output": str(args.output_jar),
                "patchedModules": {
                    name: len(entries) for name, entries in replacements.items()
                },
                "inventory": inventory(args.output_jar),
            },
            indent=2,
            sort_keys=True,
        )
    )


if __name__ == "__main__":
    main()
