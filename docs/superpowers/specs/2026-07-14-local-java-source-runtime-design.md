# OpenSPG Local Java Source Runtime Design

## Goal

Run a second OpenSPG server directly from the local `~/workspace/openspg` source tree while
MySQL, Neo4j, and MinIO remain in Docker. The existing production-like container on port `8887`
must remain running and untouched. The local source server uses port `18887`.

## Constraints

- The repository builds 44 open-source Maven modules used by the complete runtime.
- The official server image also contains 12 `com.antgroup.openspgapp-*` application modules and
  additional runtime dependencies that are not built by this repository.
- The official outer executable contains the `openspgapp` main class and `env=public`
  configuration required by the bundled management UI.
- The official server image is referenced by immutable digest. Cached base Jar, assembled runtime,
  and extracted Python/KAG runtime each carry the resolved image ID and must match before startup.
- Build, bootstrap, and startup require Java 8; this avoids producing or launching bytecode with a
  newer host JDK than the OpenSPG runtime expects.
- Query-driven vector and hybrid retrieval require CPython 3.10, `pemja==0.4.0`, and the image's
  internal `openspg-kag==0.8.0.20250703.2020` code on the host. The internal KAG build is not
  published to PyPI, so bootstrap installs public `0.8.0` dependencies and extracts the exact KAG
  and KNext code from an unstarted temporary container based on the official image.

## Architecture

The local process runs with `java -jar`; Docker is used only for existing infrastructure.

1. Build the OpenSPG Maven reactor from the local working tree.
2. Obtain and cache the complete executable Jar from the pinned official server image without
   starting another server container.
3. Read Maven coordinates from every local packaged module and every nested module in the official
   executable.
4. Replace each official nested module whose Maven coordinate has a local build. Preserve all
   official-only modules, including every `com.antgroup.openspgapp` module.
5. Replace `BOOT-INF/classes/static/**` with the checked-in local static resource directory while
   preserving the official outer application classes and runtime configuration.
6. Start the assembled Jar as a host Java 8 process on port `18887`, pointing it at the Docker
   services through their published host ports.

This coordinate-based assembly removes the current per-class patch list. Future changes in any
locally built module are included after a normal Maven package and restart.

## Components

### Runtime Assembler

`dev/release/server/assemble_local_runtime.py` owns Jar composition. It discovers local packaged
Jars, matches nested modules by `groupId`, `artifactId`, and `version`, replaces complete nested
Jars, replaces frontend static files, and verifies runtime invariants before publishing output.

Required invariants:

- At least one local module is replaced; the expected current build replaces 44 modules.
- Exactly 12 `openspgapp` modules remain.
- Every discovered local module is either replaced in the official runtime or intentionally
  preserved as an official `openspgapp` coordinate. Partial replacement is rejected.
- The official outer `Start-Class` remains `com.antgroup.openspgapp.arks.sofaboot.Application`.
- The assembled runtime contains the complete local frontend inventory and expected index file.
- Assembly uses a temporary file and atomic rename so a failed build cannot corrupt the last good
  runtime.

### Local Service Script

`scripts/local-openspg.sh` provides:

- `bootstrap`: prepare Python 3.10, install pinned public dependencies, and extract the image's exact
  KAG/KNext code without modifying the running server container.
- `build`: package the Maven reactor, obtain the official base Jar if absent, and assemble the
  complete local runtime.
- `start`: start the assembled runtime on `18887` without touching `release-openspg-server`.
- `stop`, `status`, `logs`: manage only the host Java PID.
- `restart`: rebuild, stop only the host PID, and start the new runtime.

Runtime state is stored below `runtime/local-server/` and excluded from Git.

Lifecycle commands are serialized with a file lock. The PID file is trusted only when the referenced
process command line contains the assembled runtime Jar path, so stale files or PID reuse cannot
cause the script to stop an unrelated process.

### External Services

MySQL, Neo4j, and MinIO are configured through the Spring Boot external config file and may run on
the local Docker host or on separate servers:

- `server.repository.impl.jdbc.*`
- `cloudext.graphstore.url`
- `cloudext.searchengine.url`
- `cloudext.objectstorage.url`

The local startup script does not require local infrastructure containers to exist. It only keeps the
original `release-openspg-server` container untouched when one is present.

## Runtime Configuration

The host process overrides the official container defaults:

- `server.port=18887`
- `schema.uri=http://127.0.0.1:18887`
- MySQL, Neo4j, and MinIO are read from
  `runtime/local-server/application-local.properties` by default.
- Python executable and paths: the local pinned Python environment
- Scheduler handler and metadata store default to disabled/local while the original `8887` server is
  active, so the source runtime does not consume or mutate shared scheduler jobs.

Logs and the PID file are written below `runtime/local-server/`. The process uses separate Java
heap settings from the container so both servers can coexist.

## Failure Handling

- Refuse to start if `18887` is occupied.
- Refuse to build if the official base image lacks the frontend or internal modules.
- Refuse to start when cached base/runtime/Python artifacts come from different official image IDs.
- Refuse to use `/etc/hosts` if `release-openspg-neo4j` is mapped to a non-local address; append an
  idempotent `127.0.0.1` alias only when no mapping exists.
- Refuse to publish an assembled Jar if module or frontend verification fails.
- A failed restart leaves the original `8887` container untouched.
- A stale PID file is removed only after verifying that its process no longer exists.

## Verification

- Unit tests prove coordinate matching, internal module preservation, static replacement, and
  incomplete-base rejection.
- Bootstrap verifies both CPython imports and a Java-side Pemja interpreter smoke test.
- Maven package completes for the source reactor.
- `GET http://127.0.0.1:18887/` returns the OpenSPG frontend with no failed assets.
- Authenticated text, vector, graph, hybrid, and result lookup requests pass on `18887`.
- `GET http://127.0.0.1:8887/` remains healthy before, during, and after local service startup.

