# OpenSPG Knowledge Retrieval API Design

## Context

`E:\junochan\workspace\知识库修改方案.xlsx` defines OpenSPG as the knowledge engine and capability center. This first slice only implements retrieval APIs for OpenClaw/OpenClaw-through-icbp consumption. Document import, build status, deletion, schema initialization, and QA solver service APIs stay out of scope for this slice.

The existing OpenSPG server already exposes low-level search APIs under `/public/v1/search` and graph/reasoner APIs under `/public/v1/graph`, `/public/v1/query`, and `/public/v1/reason`. Those APIs are single-project and return engine-native structures. OpenClaw needs stable multi-library retrieval endpoints that normalize text, vector, graph, and hybrid results into chunks, references, and graph entities/relationships.

## Goals

- Add stable retrieval endpoints under `/api/kb/retrieve/*`.
- Support multi-project retrieval using `kbIds`, `knowledgeIds`, or `projectIds`, with all three treated as project ids for this first OpenSPG-side slice.
- Normalize search results into `chunks`, `references`, `graph`, `rankTrace`, and `resultId`.
- Support the current `knowledge-retrieve` skill's two retrieval shapes: text multi-hit material that can be mapped to `records[].segment.content`, and query-only graph retrieval that returns `entities`, `relationships`, `chunks`, and `references`.
- Accept plain `query` text for vector, graph, and hybrid retrieval. OpenSPG embeds query text using the project's configured vectorizer before issuing vector search.
- Keep old `/public/v1/search/*` APIs unchanged.

## Non-Goals

- No document import/upsert/delete/status APIs in this slice.
- No standalone embedding management API in this slice; query embedding is only an internal retrieval step.
- No KAG planner/QA answer synthesis.
- No persistence for large result detail beyond a bounded, ten-minute in-memory `resultId` cache suitable for immediate follow-up calls.

## API Surface

All endpoints accept and return JSON.

- `POST /api/kb/retrieve/text`
- `POST /api/kb/retrieve/vector`
- `POST /api/kb/retrieve/graph`
- `POST /api/kb/retrieve/hybrid`
- `GET /api/kb/retrieve/result/{resultId}`

Request fields:

- `query`: user query text.
- `projectIds`: OpenSPG project ids.
- `kbIds`: alias for OpenSPG project ids in this first slice.
- `knowledgeIds`: compatibility alias for OpenSPG project ids.
- `topK`: requested maximum results, default 10.
- `filters`: metadata filters accepted and echoed in trace; this first implementation does not push all arbitrary filters down to every backend.
- `labelConstraints`: optional text search labels.
- `vectorLabel`, `vectorPropertyKey`, optional `queryVector`, `efSearch`: vector retrieval controls. If `queryVector` is absent, OpenSPG vectorizes `query` with the scoped project's vectorizer.
- `entityIds`, `entityType`, `depth`, `direction`: graph retrieval seed inputs.
- `mode`, `modes`, `returnGraph`: graph and hybrid retrieval controls. `mode=hybrid` is accepted for the skill-compatible graph flow.
- `includeReferences`, `includeChunkContent`, `onlyNeedContext`: accepted for skill-compatible graph requests. Setting `includeChunkContent=false` removes content from chunks, references, records, and their top-level content metadata; these fields do not invoke answer generation.

Response fields:

- `mode`: `text`, `vector`, `graph`, or `hybrid`.
- `resultId`: id for immediate detail lookup.
- `chunks`: normalized textual records.
- `references`: citation-style records tied to chunks/documents when available.
- `graph`: `entities`, `relationships`, and optional `paths`.
- `rankTrace`: per-mode counts, warnings, and project ids.
- `message`: non-fatal warning or unsupported-mode explanation.

Compatibility projection:

- Text and hybrid responses include enough chunk fields for icbp to project OpenSPG results back to the old `records[].segment.content/document/score` shape.
- Graph responses include enough graph fields for icbp to project OpenSPG results back to the old `entities/relationships/chunks/references` shape used by `knowledge-retrieve` and `knowledge-wiki`.

## Architecture

Create a focused retrieval manager in `server/biz/service` and a controller in `server/api/http-server`. Request/response DTOs live in `server/api/facade`, matching existing DTO placement.

The manager reuses existing OpenSPG backend clients:

- Text: `IdxDataQueryService` with `FullTextSearchQuery` per project.
- Vector: resolve candidate vector targets from `vectorLabel`, `labelConstraints`, `entityType`, or project schema; embed `query` through the project vectorizer when `queryVector` is absent; then call `IdxDataQueryService` with `VectorSearchQuery` per project/target.
- Graph: when seed entities are provided, use `LPGDataQueryService` with `VertexLPGRecordQuery` or `OneHopLPGRecordQuery`. When only `query` is provided, first run text search across the scoped projects to discover seed records, then expand their one-hop graph and normalize the result. This is required for the current-user graph skill flow, which sends a user question rather than internal entity ids.
- Hybrid: run only the selected modes from the same `query`, including query embedding for vector and query-driven seed discovery for graph. Cross-mode and cross-project chunk lists are merged with reciprocal rank fusion; IDs include project, label, and record ID so records from different labels are not collapsed.

The first implementation treats `kbIds` and `projectIds` as the same id space. icbp maps local knowledge ids to OpenSPG projects before calling OpenSPG directly.

## Access And Error Handling

- The image's `AclFilter` protects `/api/kb/*`; callers need an authenticated OpenSPG session. The controller additionally requires `MEMBER` access to every requested OpenSPG project and repeats that check for cached result lookup. Super accounts retain the existing platform-level bypass.
- The icbp gateway remains responsible for calculating allowed knowledge/project/document scope and filtering returned evidence before it calls OpenSPG, as defined by the source workbook. OpenClaw calls icbp rather than OpenSPG directly.
- Empty or non-positive project scope, missing mode-specific query inputs, invalid direction/modes, non-finite or oversized vectors, and `efSearch < topK` return HTTP 400.
- Vector requests without `queryVector` embed `query` using the project vectorizer. If vectorizer configuration or vector labels cannot be resolved, the response keeps text/graph results when possible and records a warning in `rankTrace.warnings`.
- Per-project failures are recorded in `rankTrace.warnings`; other projects still return results.
- Graph retrieval without explicit entity seeds attempts query-driven seed discovery and includes those seed chunks/references in the response. If no seeds are found, it returns an empty graph with a warning.
- Graph expansion is limited to 10 one-hop seeds. Output is capped at 500 entities and 1,000 relationships per response, and relationships whose retained endpoints are absent are removed; truncation is reported in `rankTrace.warnings`.
- All Pemja calls are serialized because KAG initialization uses process-level Python environment/config state. Pemja INFO logs contain class/method/project identifiers but not vectorizer credentials or user query payloads.

## Testing

- Unit-test request scope resolution and topK defaults.
- Unit-test normalization from `IdxRecord` to chunk/reference output.
- Unit-test hybrid deduplication and trace generation.
- Unit-test query-driven vector target resolution and query-vector fallback behavior.
- Compile the touched Maven modules.
- After container sync, verify endpoint reachability with `curl` against `release-openspg-server:8887`.

## Deployment

Build the touched modules from `~/workspace/openspg`, then run `dev/release/server/overlay_kb_retrieval.py` against the complete original container Jar. Deploy the overlay output, not the local executable Jar: the image contains 12 `openspgapp` modules that are required by the bundled frontend but are not produced by the open-source Maven reactor. Restart `release-openspg-server`, verify the UI has no failed HTTP requests, then run authenticated smoke tests for all retrieval routes.
