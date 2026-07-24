#!/usr/bin/env python3
"""Assemble a local OpenSPG runtime from an official executable Jar."""

import argparse
import hashlib
import io
import json
import os
import stat
import tempfile
import zipfile
from pathlib import Path


MANIFEST_ENTRY = "META-INF/MANIFEST.MF"
CLASSPATH_INDEX = "BOOT-INF/classpath.idx"
LIB_PREFIX = "BOOT-INF/lib/"
STATIC_PREFIX = "BOOT-INF/classes/static/"
STATIC_INDEX = STATIC_PREFIX + "index.html"
EXPECTED_START_CLASS = "com.antgroup.openspgapp.arks.sofaboot.Application"
EXPECTED_OPENSPGAPP_MODULES = 12
DEFAULT_STATIC_RELATIVE = Path(
    "server/arks/sofaboot/src/main/resources/static"
)
EXCLUDED_CLASSIFIERS = ("executable", "sources", "javadoc", "tests")
EXCLUDED_DISCOVERY_DIRS = (".git", ".worktrees")
SIGNATURE_EXTENSIONS = (".sf", ".rsa", ".dsa", ".ec")
DEFAULT_DROPPED_LIBRARIES = frozenset(
    (
        "BOOT-INF/lib/asm-3.1.jar",
    )
)


def _parse_properties(data):
    properties = {}
    for raw_line in data.decode("iso-8859-1").splitlines():
        line = raw_line.strip()
        if not line or line.startswith(("#", "!")):
            continue
        separator = "=" if "=" in line else ":" if ":" in line else None
        if separator is None:
            parts = line.split(None, 1)
            key = parts[0]
            value = parts[1] if len(parts) == 2 else ""
        else:
            key, value = line.split(separator, 1)
        properties[key.strip()] = value.strip()
    return properties


def _coordinates_from_archive(archive):
    coordinates = set()
    for name in archive.namelist():
        if not (
            name.startswith("META-INF/maven/")
            and name.endswith("/pom.properties")
        ):
            continue
        properties = _parse_properties(archive.read(name))
        coordinate = tuple(
            properties.get(key, "").strip()
            for key in ("groupId", "artifactId", "version")
        )
        if all(coordinate):
            coordinates.add(coordinate)
    return coordinates


def _zip_source(source):
    if isinstance(source, (bytes, bytearray, memoryview)):
        return io.BytesIO(bytes(source))
    return source


def _source_description(source):
    if isinstance(source, (bytes, bytearray, memoryview)):
        return "in-memory Jar"
    return str(source)


def read_maven_coordinates(jar_source):
    """Read all Maven coordinates declared by pom.properties entries in a Jar."""
    try:
        with zipfile.ZipFile(_zip_source(jar_source)) as archive:
            return _coordinates_from_archive(archive)
    except (OSError, zipfile.BadZipFile) as error:
        raise RuntimeError(
            f"cannot read Maven coordinates from {_source_description(jar_source)}: {error}"
        ) from error


def _has_excluded_classifier(path):
    lower_name = path.name.lower()
    return any(
        lower_name.endswith(f"-{classifier}.jar")
        for classifier in EXCLUDED_CLASSIFIERS
    )


def _is_in_excluded_discovery_dir(repo_root, path):
    try:
        parts = path.relative_to(repo_root).parts
    except ValueError:
        return False
    return any(part in EXCLUDED_DISCOVERY_DIRS for part in parts)


def discover_local_modules(repo_root):
    """Map Maven coordinates to regular module Jars below **/target/*.jar."""
    repo_root = Path(repo_root)
    modules = {}
    for path in sorted(repo_root.glob("**/target/*.jar")):
        if _has_excluded_classifier(path) or _is_in_excluded_discovery_dir(repo_root, path):
            continue
        try:
            with zipfile.ZipFile(path) as archive:
                names = archive.namelist()
                if any(name.startswith("BOOT-INF/") for name in names):
                    continue
                coordinates = _coordinates_from_archive(archive)
        except (OSError, zipfile.BadZipFile) as error:
            raise RuntimeError(f"cannot inspect local Jar {path}: {error}") from error

        if len(coordinates) > 1:
            details = ", ".join(":".join(item) for item in sorted(coordinates))
            raise RuntimeError(
                f"local Jar {path} declares multiple Maven coordinates: {details}"
            )
        if not coordinates:
            continue
        coordinate = next(iter(coordinates))
        previous = modules.get(coordinate)
        if previous is not None and previous != path:
            raise RuntimeError(
                "multiple local Jars declare Maven coordinate "
                f"{':'.join(coordinate)}: {previous}, {path}"
            )
        modules[coordinate] = path
    return modules


def _manifest_attributes(data):
    logical_lines = []
    for line in data.decode("utf-8").splitlines():
        if line == "":
            break
        if line.startswith(" ") and logical_lines:
            logical_lines[-1] += line[1:]
        else:
            logical_lines.append(line)
    attributes = {}
    for line in logical_lines:
        if ":" not in line:
            continue
        key, value = line.split(":", 1)
        attributes[key.strip().casefold()] = value.strip()
    return attributes


def _is_library(name):
    return name.startswith(LIB_PREFIX) and name.endswith(".jar") and not name.endswith("/")


def _is_openspgapp(name):
    return _is_library(name) and "openspgapp-" in Path(name).name


def _is_static_entry(name):
    return name.startswith(STATIC_PREFIX)


def _is_signature_entry(name):
    normalized = name.casefold()
    return normalized.startswith("meta-inf/") and normalized.endswith(
        SIGNATURE_EXTENSIONS
    )


def _collect_static_files(static_dir):
    static_dir = Path(static_dir)
    if not static_dir.is_dir():
        raise RuntimeError(f"static directory does not exist: {static_dir}")
    if not (static_dir / "index.html").is_file():
        raise RuntimeError(f"static directory must contain index.html: {static_dir}")

    files = {}
    for path in sorted(static_dir.rglob("*")):
        if path.is_symlink():
            raise RuntimeError(f"static directory contains a symbolic link: {path}")
        if not path.is_file():
            continue
        relative = path.relative_to(static_dir).as_posix()
        files[STATIC_PREFIX + relative] = path.read_bytes()
    return files


def _validate_base_and_plan_replacements(
    base_jar, local_modules, expected_app_modules
):
    if expected_app_modules < 0:
        raise ValueError("expected_app_modules must not be negative")
    base_jar = Path(base_jar)
    if not base_jar.is_file():
        raise RuntimeError(f"base runtime Jar does not exist: {base_jar}")

    try:
        with zipfile.ZipFile(base_jar) as archive:
            names = archive.namelist()
            if len(names) != len(set(names)):
                raise RuntimeError("base runtime contains duplicate ZIP entries")
            signature_entries = sorted(name for name in names if _is_signature_entry(name))
            if signature_entries:
                raise RuntimeError(
                    "base runtime contains outer signature entries: "
                    + ", ".join(signature_entries)
                )
            if MANIFEST_ENTRY not in names:
                raise RuntimeError("base runtime is missing META-INF/MANIFEST.MF")
            manifest = archive.read(MANIFEST_ENTRY)
            start_class = _manifest_attributes(manifest).get("start-class")
            if start_class != EXPECTED_START_CLASS:
                raise RuntimeError(
                    "base runtime Start-Class differs: "
                    f"expected {EXPECTED_START_CLASS}, got {start_class!r}"
                )
            if STATIC_INDEX not in names:
                raise RuntimeError("base runtime is missing the frontend index")

            libraries = sorted(name for name in names if _is_library(name))
            if not libraries:
                raise RuntimeError("base runtime does not contain BOOT-INF/lib modules")
            app_modules = [name for name in libraries if _is_openspgapp(name)]
            if len(app_modules) != expected_app_modules:
                raise RuntimeError(
                    "base runtime openspgapp module count differs: "
                    f"expected {expected_app_modules}, got {len(app_modules)}"
                )

            replacements = {}
            additions = {}
            preserved_app_coordinates = set()
            for entry in libraries:
                coordinates = read_maven_coordinates(archive.read(entry))
                if _is_openspgapp(entry):
                    preserved_app_coordinates.update(coordinates)
                    continue
                matches = {
                    coordinate: local_modules[coordinate]
                    for coordinate in coordinates
                    if coordinate in local_modules
                }
                if len(coordinates) > 1 and matches:
                    details = ", ".join(
                        ":".join(coordinate) for coordinate in sorted(coordinates)
                    )
                    raise RuntimeError(
                        f"official module {entry} declares multiple Maven coordinates "
                        f"and intersects local modules: {details}"
                    )
                matching_paths = set(matches.values())
                if len(matching_paths) > 1:
                    details = ", ".join(
                        f"{':'.join(coordinate)}={path}"
                        for coordinate, path in sorted(matches.items())
                    )
                    raise RuntimeError(
                        f"official module {entry} matches multiple local Jars: {details}"
                    )
                if matching_paths:
                    path = next(iter(matching_paths))
                    coordinate = sorted(
                        key for key, value in matches.items() if value == path
                    )[0]
                    replacements[entry] = (coordinate, path)
    except zipfile.BadZipFile as error:
        raise RuntimeError(f"base runtime is not a valid Jar: {base_jar}") from error

    if not replacements:
        raise RuntimeError("no local modules match the official runtime")
    replaced_coordinates = {
        coordinate for coordinate, _path in replacements.values()
    }
    unmatched_coordinates = (
        set(local_modules) - replaced_coordinates - preserved_app_coordinates
    )
    used_entries = set(libraries)
    for coordinate in sorted(unmatched_coordinates):
        path = local_modules[coordinate]
        entry = LIB_PREFIX + path.name
        if entry in used_entries:
            raise RuntimeError(
                "local module missing from the official runtime conflicts with "
                f"existing runtime entry {entry}: {':'.join(coordinate)}"
            )
        used_entries.add(entry)
        additions[entry] = (coordinate, path)
    return replacements, additions


def _rewrite_classpath_entries(data, added_entries, dropped_entries):
    if not added_entries and not dropped_entries:
        return data
    lines = data.decode("utf-8").splitlines()
    if dropped_entries:
        dropped_markers = {f'- "{entry}"' for entry in dropped_entries}
        lines = [line for line in lines if line.strip() not in dropped_markers]
    text = "\n".join(lines)
    if text:
        text += "\n"
    for entry in sorted(added_entries):
        text += f'- "{entry}"\n'
    return text.encode("utf-8")


def _write_runtime(
    base_jar,
    temporary,
    static_files,
    replacements,
    additions,
    dropped_libraries,
):
    with zipfile.ZipFile(base_jar) as original, zipfile.ZipFile(
        temporary, "w"
    ) as assembled:
        assembled.comment = original.comment
        for info in original.infolist():
            if _is_static_entry(info.filename):
                continue
            if info.filename in dropped_libraries:
                continue
            replacement = replacements.get(info.filename)
            if replacement is None:
                data = original.read(info.filename)
            else:
                data = replacement[1].read_bytes()
            if info.filename == CLASSPATH_INDEX:
                data = _rewrite_classpath_entries(data, additions, dropped_libraries)
            assembled.writestr(info, data)
        for name, (_coordinate, path) in sorted(additions.items()):
            assembled.writestr(
                name, path.read_bytes(), compress_type=zipfile.ZIP_STORED
            )
        for name, data in sorted(static_files.items()):
            assembled.writestr(name, data, compress_type=zipfile.ZIP_DEFLATED)


def _entry_digest(archive, name):
    digest = hashlib.sha256()
    with archive.open(name) as stream:
        while True:
            chunk = stream.read(1024 * 1024)
            if not chunk:
                break
            digest.update(chunk)
    return digest.digest()


def _path_digest(path):
    digest = hashlib.sha256()
    with Path(path).open("rb") as stream:
        while True:
            chunk = stream.read(1024 * 1024)
            if not chunk:
                break
            digest.update(chunk)
    return digest.digest()


def _verify_runtime(
    base_jar,
    assembled_jar,
    output_jar,
    static_files,
    replacements,
    additions,
    dropped_libraries,
    expected_app_modules,
):
    with zipfile.ZipFile(base_jar) as original, zipfile.ZipFile(
        assembled_jar
    ) as assembled:
        bad_entry = assembled.testzip()
        if bad_entry is not None:
            raise RuntimeError(f"assembled runtime contains a corrupt entry: {bad_entry}")

        original_names = set(original.namelist())
        output_names = set(assembled.namelist())
        original_non_static = {
            name for name in original_names if not _is_static_entry(name)
        }
        output_non_static = {name for name in output_names if not _is_static_entry(name)}
        expected_non_static = (original_non_static - set(dropped_libraries)) | set(additions)
        if output_non_static != expected_non_static:
            raise RuntimeError("assembled runtime changed non-static outer entries")

        output_static = {name for name in output_names if _is_static_entry(name)}
        if output_static != set(static_files):
            raise RuntimeError("assembled runtime static inventory differs from static_dir")
        for name, data in static_files.items():
            if assembled.read(name) != data:
                raise RuntimeError(f"assembled runtime static file differs: {name}")

        if assembled.read(MANIFEST_ENTRY) != original.read(MANIFEST_ENTRY):
            raise RuntimeError("assembled runtime changed META-INF/MANIFEST.MF")
        start_class = _manifest_attributes(assembled.read(MANIFEST_ENTRY)).get(
            "start-class"
        )
        if start_class != EXPECTED_START_CLASS:
            raise RuntimeError(f"assembled runtime has an invalid Start-Class: {start_class!r}")

        for name in sorted(original_non_static):
            if name in dropped_libraries:
                continue
            if name in replacements:
                continue
            if name == CLASSPATH_INDEX and (additions or dropped_libraries):
                continue
            if _entry_digest(original, name) != _entry_digest(assembled, name):
                raise RuntimeError(f"assembled runtime changed official entry: {name}")

        for name, (_, path) in replacements.items():
            if _entry_digest(assembled, name) != _path_digest(path):
                raise RuntimeError(f"assembled runtime replacement differs: {name}")
            if (
                assembled.getinfo(name).compress_type
                != original.getinfo(name).compress_type
            ):
                raise RuntimeError(
                    f"assembled runtime changed nested Jar compression: {name}"
                )

        for name, (_, path) in additions.items():
            if _entry_digest(assembled, name) != _path_digest(path):
                raise RuntimeError(f"assembled runtime added module differs: {name}")
            if assembled.getinfo(name).compress_type != zipfile.ZIP_STORED:
                raise RuntimeError(
                    f"assembled runtime added module is not stored: {name}"
                )
        if (additions or dropped_libraries) and CLASSPATH_INDEX in output_names:
            classpath_index = assembled.read(CLASSPATH_INDEX).decode("utf-8")
            for name in additions:
                if f'- "{name}"' not in classpath_index:
                    raise RuntimeError(
                        f"assembled runtime classpath index is missing added module: {name}"
                    )
            for name in dropped_libraries:
                if f'- "{name}"' in classpath_index:
                    raise RuntimeError(
                        f"assembled runtime classpath index still contains dropped module: {name}"
                    )

        app_modules = sorted(name for name in output_names if _is_openspgapp(name))
        if len(app_modules) != expected_app_modules:
            raise RuntimeError(
                "assembled runtime openspgapp module count differs: "
                f"expected {expected_app_modules}, got {len(app_modules)}"
            )
        if STATIC_INDEX not in output_static:
            raise RuntimeError("assembled runtime is missing the static index")

        inventory = {
            "libraryModules": sum(_is_library(name) for name in output_names),
            "openspgappModules": len(app_modules),
            "outerEntries": len(assembled.infolist()),
            "startClass": start_class,
            "staticBytes": sum(len(data) for data in static_files.values()),
            "staticFiles": len(static_files),
        }

    replaced_modules = []
    for entry, (coordinate, path) in sorted(replacements.items()):
        replaced_modules.append(
            {
                "coordinate": list(coordinate),
                "entry": entry,
                "localJar": str(path),
            }
        )
    added_modules = []
    for entry, (coordinate, path) in sorted(additions.items()):
        added_modules.append(
            {
                "coordinate": list(coordinate),
                "entry": entry,
                "localJar": str(path),
            }
        )
    return {
        "addedModules": added_modules,
        "droppedLibraries": sorted(dropped_libraries),
        "inventory": inventory,
        "output": str(output_jar),
        "replacedModules": replaced_modules,
    }


def assemble_local_runtime(
    repo_root,
    base_jar,
    static_dir,
    output_jar,
    *,
    expected_app_modules=EXPECTED_OPENSPGAPP_MODULES,
):
    """Assemble and atomically publish a local runtime Jar."""
    repo_root = Path(repo_root)
    base_jar = Path(base_jar)
    static_dir = Path(static_dir)
    output_jar = Path(output_jar)

    static_files = _collect_static_files(static_dir)
    local_modules = discover_local_modules(repo_root)
    replacements, additions = _validate_base_and_plan_replacements(
        base_jar, local_modules, expected_app_modules
    )
    with zipfile.ZipFile(base_jar) as archive:
        dropped_libraries = set(DEFAULT_DROPPED_LIBRARIES).intersection(archive.namelist())

    output_jar.parent.mkdir(parents=True, exist_ok=True)
    descriptor, temporary_name = tempfile.mkstemp(
        prefix=f".{output_jar.name}.", suffix=".tmp", dir=output_jar.parent
    )
    os.close(descriptor)
    temporary = Path(temporary_name)
    try:
        _write_runtime(
            base_jar,
            temporary,
            static_files,
            replacements,
            additions,
            dropped_libraries,
        )
        report = _verify_runtime(
            base_jar,
            temporary,
            output_jar,
            static_files,
            replacements,
            additions,
            dropped_libraries,
            expected_app_modules,
        )
        os.chmod(temporary, stat.S_IMODE(base_jar.stat().st_mode))
        os.replace(temporary, output_jar)
        return report
    finally:
        if temporary.exists():
            temporary.unlink()


def parse_args(argv=None):
    parser = argparse.ArgumentParser(
        description="Assemble a local OpenSPG runtime from an official executable Jar."
    )
    default_repo = Path(__file__).resolve().parents[3]
    parser.add_argument("--repo-root", type=Path, default=default_repo)
    parser.add_argument("--base-jar", type=Path, required=True)
    parser.add_argument("--static-dir", type=Path)
    parser.add_argument("--output-jar", type=Path, required=True)
    return parser.parse_args(argv)


def main(argv=None):
    args = parse_args(argv)
    static_dir = args.static_dir or args.repo_root / DEFAULT_STATIC_RELATIVE
    report = assemble_local_runtime(
        args.repo_root,
        args.base_jar,
        static_dir,
        args.output_jar,
    )
    print(json.dumps(report, indent=2, sort_keys=True))
    return report


if __name__ == "__main__":
    main()
