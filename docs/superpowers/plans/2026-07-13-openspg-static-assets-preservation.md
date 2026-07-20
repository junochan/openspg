# OpenSPG Frontend Static Assets Preservation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [x]`) syntax for tracking.

**Goal:** Restore the original OpenSPG frontend and make it part of every locally built executable service Jar.

**Architecture:** Treat the oldest container Jar backup as the one-time source of truth, extract its Spring Boot static resource subtree into the standard `arks-sofaboot` resource directory, and verify exact inventory at source, build, and runtime boundaries.

**Tech Stack:** Spring Boot 2.5.7, Maven, ZIP/Jar archives, Docker, HTTP smoke tests

---

### Task 1: Establish The Failing Baseline

**Files:**
- Verify: `server/arks/sofaboot/src/main/resources/static/index.html`

- [x] Run `test -f server/arks/sofaboot/src/main/resources/static/index.html` and verify it exits with status 1.
- [x] Inspect the original backup and verify it has 291 static files, 31,519,296 uncompressed bytes, and a 6,239-byte `index.html`.

### Task 2: Import The Original Frontend Bundle

**Files:**
- Create: `server/arks/sofaboot/src/main/resources/static/**`

- [x] Copy `/arks-sofaboot-0.0.1-SNAPSHOT-executable.jar.bak-20260713141125` from the container to `/tmp/openspg-original-with-frontend.jar`.
- [x] Extract `BOOT-INF/classes/static/**` under `/tmp/openspg-original-static/`.
- [x] Copy the contents of the extracted `static` directory into `server/arks/sofaboot/src/main/resources/static/`.
- [x] Verify source inventory is exactly 291 files and 31,519,296 bytes.
- [x] Verify `index.html` SHA-256 is `8a761d476b346e27f7caac5aef78f5c5895007efc2937521f41a8f7456812269`.

### Task 3: Build And Inspect The Executable Jar

**Files:**
- Build output: `dev/release/server/target/arks-sofaboot-0.0.1-SNAPSHOT-executable.jar`

- [x] Run `mvn -B -ntp -pl server/arks/sofaboot -am -DskipTests -Dmaven.test.skip=true -Dspotless.check.skip=true package`.
- [x] Verify Maven reports `BUILD SUCCESS`.
- [x] Verify the built Jar has exactly 291 files under `BOOT-INF/classes/static/` with the expected index hash.

### Task 4: Build A Runtime-Preserving Overlay

**Files:**
- Create: `dev/release/server/overlay_kb_retrieval.py`
- Create: `dev/release/server/test_overlay_kb_retrieval.py`
- Build output: `/tmp/openspg-original-kb-patched.jar`

- [x] Write tests proving nested Jar updates preserve unrelated classes and outer Jar updates preserve frontend and openspgapp entries.
- [x] Run `python3 -m unittest dev/release/server/test_overlay_kb_retrieval.py -v` and verify all three tests pass.
- [x] Run `python3 dev/release/server/overlay_kb_retrieval.py --base-jar /tmp/openspg-original-with-frontend.jar --output-jar /tmp/openspg-original-kb-patched.jar`.
- [x] Verify the overlay output has 291 static files, 12 openspgapp modules, no missing or extra outer entries, and only four changed nested module Jars.

### Task 5: Deploy Without Losing The Frontend

**Files:**
- Runtime: `/arks-sofaboot-0.0.1-SNAPSHOT-executable.jar` in `release-openspg-server`

- [x] Back up the current runtime Jar with a timestamped filename.
- [x] Copy `/tmp/openspg-original-kb-patched.jar` into the container. Do not copy the local executable Jar directly because it lacks the image's openspgapp modules.
- [x] Restart `release-openspg-server` and wait for it to become ready.
- [x] Verify all static paths and openspgapp modules remain present after the startup patch.

### Task 6: Run Frontend And Retrieval Regressions

**Files:**
- Verify: runtime HTTP responses only

- [x] Verify `GET /` returns HTTP 200 and a non-empty HTML document.
- [x] Parse all local script and stylesheet URLs from `index.html`; verify every URL returns HTTP 200 and non-empty content.
- [x] Verify runtime static inventory still contains all 291 paths from the original bundle.
- [x] Load the page in a browser and verify there are no failed HTTP responses and the login view renders.
- [x] Verify query-driven vector retrieval returns at least one chunk and no warning.
- [x] Verify hybrid retrieval returns chunks, entities, and relationships with no warning.
- [x] Verify graph retrieval returns entities and relationships with no warning.
- [x] Verify result lookup returns the cached retrieval result.

