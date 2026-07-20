# OpenSPG Local Java Source Runtime Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development
> (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use
> checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build and run a second OpenSPG server from the local source tree on port `18887` while
leaving the existing Docker server on `8887` untouched.

**Architecture:** Package local Maven modules, replace matching modules in the complete official
runtime by Maven coordinate, preserve official-only application modules, and launch the assembled
Jar as a host Java process. Existing Docker containers continue to provide MySQL, Neo4j, and MinIO.

**Tech Stack:** Java 8, Maven, Python 3, ZIP/Jar archives, Bash, Docker Compose

---

### Task 1: Runtime Assembler Tests

**Files:**
- Create: `dev/release/server/test_assemble_local_runtime.py`

- [x] Create synthetic outer and nested Jars with Maven `pom.properties` coordinates.
- [x] Add a failing test proving a local module replaces the matching official nested Jar.
- [x] Add a failing test proving `openspgapp` modules and official outer application classes remain.
- [x] Add a failing test proving local static files replace the base static subtree.
- [x] Add a failing test proving an incomplete official base is rejected.
- [x] Run `python3 -m unittest dev/release/server/test_assemble_local_runtime.py -v` and verify the
  tests fail because `assemble_local_runtime.py` does not exist.

### Task 2: Runtime Assembler

**Files:**
- Create: `dev/release/server/assemble_local_runtime.py`

- [x] Implement Maven coordinate extraction from packaged and nested Jars.
- [x] Discover local reactor Jars below `**/target/*.jar`, excluding executable, sources, tests, and
  javadoc artifacts.
- [x] Replace matching nested Jars in a copy of the complete official executable.
- [x] Replace the entire frontend static subtree from
  `server/arks/sofaboot/src/main/resources/static/`.
- [x] Verify the official start class, 12 internal modules, local static inventory, and replacement
  count before atomically publishing the output.
- [x] Run `python3 -m unittest dev/release/server/test_assemble_local_runtime.py -v` and verify all
  tests pass.

### Task 3: Local Service Script Tests And Implementation

**Files:**
- Create: `scripts/local-openspg.sh`
- Modify: `.gitignore`

- [x] Add `runtime/local-server/` to `.gitignore`.
- [x] Implement `bootstrap`, `build`, `start`, `stop`, `restart`, `status`, and `logs` commands.
- [x] Make `build` package `server/arks/sofaboot` with its reactor dependencies and assemble the
  complete runtime from the official image.
- [x] Make `start` validate infrastructure, port `18887`, Python, runtime Jar, and PID state before
  launching Java in the background.
- [x] Detach the Java process into its own session and track the real JVM PID for lifecycle commands.
- [x] Pass host-port overrides for MySQL, Neo4j, MinIO, schema URI, and Python paths.
- [x] Add an idempotent host alias for project-level Docker Neo4j URLs and disable scheduler
  execution by default while the existing server remains active.
- [x] Run `bash -n scripts/local-openspg.sh` and verify syntax succeeds.
- [x] Run the script with an unsupported command and verify it exits non-zero with usage text.

### Task 4: Python Runtime Bootstrap

**Files:**
- Runtime only: `runtime/local-server/python/`

- [x] Install Python `3.10.16` through the existing pyenv installation when absent.
- [x] Create the local virtual environment.
- [x] Install `pemja==0.4.0` and public `openspg-kag==0.8.0` dependencies.
- [x] Extract the image's `kag`, `knext`, and
  `openspg_kag-0.8.0.20250703.2020.dist-info` trees from an unstarted temporary container.
- [x] Verify imports with `KAG_PROJECT_ID` and `KAG_PROJECT_HOST_ADDR` set.
- [x] Verify the Pemja native extension from the Java process and confirm `libpython3.10` is loadable.

### Task 5: Build And Start Port 18887

**Files:**
- Runtime only: `runtime/local-server/openspg-server.jar`
- Runtime only: `runtime/local-server/openspg.log`

- [x] Record successful HTTP status and index hash from `http://127.0.0.1:8887/`.
- [x] Run `scripts/local-openspg.sh build`.
- [x] Verify the runtime assembler replaced all currently available local source modules and kept 12
  internal modules.
- [x] Run `scripts/local-openspg.sh start`.
- [x] Wait for `http://127.0.0.1:18887/` to return HTTP 200.
- [x] Verify the existing `8887` server remains HTTP 200 with the same index hash.

### Task 6: End-To-End Regression

**Files:**
- Verify runtime only

- [x] Load `18887` in Playwright and verify title `OpenSPG` with no failed HTTP responses.
- [x] Run authenticated text, query-driven vector, query-driven graph, hybrid, and result lookup
  requests against `18887`.
- [x] Verify vector and hybrid return no embedding warnings.
- [x] Verify unauthenticated retrieval is rejected.
- [x] Recheck `release-openspg-server` status and `http://127.0.0.1:8887/` health.
- [x] Run `git diff --check` and report unrelated pre-existing worktree changes without reverting
  them.

### Task 7: Runtime Hardening Review Fixes

**Files:**
- Modify: `scripts/local-openspg.sh`
- Modify: `dev/release/server/assemble_local_runtime.py`
- Modify: `dev/release/server/test_assemble_local_runtime.py`
- Create: `dev/release/server/PemjaSmoke.java`

- [x] Serialize lifecycle commands with a file lock.
- [x] Validate PID identity from `/proc/<pid>/cmdline` before `status`, `stop`, or stale PID cleanup.
- [x] Reject non-local `/etc/hosts` mappings for `release-openspg-neo4j` and append only an
  idempotent localhost alias.
- [x] Pin the default official image by digest and record resolved image IDs for the base Jar,
  assembled runtime, and Python/KAG extraction.
- [x] Reject startup when cached runtime artifacts come from different image IDs.
- [x] Fail assembly when a discovered local module is not represented by the official runtime or an
  intentionally preserved `openspgapp` coordinate.
- [x] Verify bootstrap with a Java-side Pemja smoke test.
- [x] Reject build/start/bootstrap under non-Java-8 runtimes.
- [x] Re-run unit tests, shell syntax check, whitespace check, Maven package/assembly, UI health, and
  retrieval E2E after hardening.

