# TuGraph Writer Parse Fix Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Fix TuGraph graph writes so knowledge-task writer jobs can complete on the new TuGraph + qdrant backend.

**Architecture:** Keep the scheduler and writer task flow intact. Patch the TuGraph plugin request handling so it accepts the payload shape emitted by the current writer path, then verify the existing writer job can progress past the TuGraph upsert stage without parse errors.

**Tech Stack:** Java 8, C++ TuGraph plugins, Maven test modules.

---

### Task 1: Reproduce and lock the writer payload shape

**Files:**
- Test: `runtime/local-server/openspg.log`
- Test: `cloudext/impl/graph-store/tugraph/src/main/resources/plugins/upsert_vertices.cpp`
- Test: `cloudext/impl/graph-store/tugraph/src/main/resources/plugins/upsert_edges.cpp`

- [ ] **Step 1: Capture the writer failure payload**

Inspect the existing `Writer` failure logs for the `json.exception.parse_error.101` message and confirm the payload starts with a quoted JSON object string.

- [ ] **Step 2: Confirm the plugin request contract**

Review the TuGraph plugin sources and keep the request contract focused on `request -> JSON object` for both vertex and edge upserts.

### Task 2: Make TuGraph plugin request parsing tolerant

**Files:**
- Modify: `cloudext/impl/graph-store/tugraph/src/main/resources/plugins/upsert_vertices.cpp`
- Modify: `cloudext/impl/graph-store/tugraph/src/main/resources/plugins/upsert_edges.cpp`

- [ ] **Step 1: Add request normalization**

Add a helper that parses the raw request, falls back to stripping one wrapping quote layer when the request is delivered as a quoted JSON object string, and then parses the normalized JSON.

- [ ] **Step 2: Use the helper in both plugins**

Replace the direct `json::parse(request)` calls in vertex and edge upsert plugins with the normalized parser.

### Task 3: Verify the writer job progresses past upsert

**Files:**
- Test: `runtime/local-server/openspg.log`
- Test: `runtime/local-server/openspg.pid`

- [ ] **Step 1: Restart the local server**

Restart the local OpenSPG service so the updated plugin resources are loaded.

- [ ] **Step 2: Submit the same knowledge task again**

Re-run the writer job for `projectId=13` and confirm the `Writer` node no longer fails on TuGraph parse errors.

- [ ] **Step 3: Check the scheduler instance**

Verify the instance transitions beyond `Writer ERROR` and note the new terminal status.
