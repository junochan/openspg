# OpenSPG Knowledge Retrieval API Design

## Context

`E:\junochan\workspace\知识库修改方案.xlsx` defines OpenSPG as the knowledge engine and capability center. This first slice only implements retrieval APIs for OpenClaw/OpenClaw-through-icbp consumption. Document import, build status, deletion, schema initialization, and QA solver service APIs stay out of scope for this slice.

The existing OpenSPG server already exposes low-level search APIs under `/public/v1/search` and graph/reasoner APIs under `/public/v1/graph`, `/public/v1/query`, and `/public/v1/reason`. Those APIs are single-project and return engine-native structures. OpenClaw needs stable multi-library retrieval endpoints that normalize text, vector, graph, and hybrid results into chunks, references, and graph entities/relationships.

## Goals

- Add stable retrieval endpoints under `/api/kb/retrieve/*`.
- Support multi-project retrieval using `kbIds` or `projectIds`, with `kbIds` treated as project ids for this first OpenSPG-side slice.
- Normalize search results into `chunks`, `references`, `graph`, `rankTrace`, and `resultId`.
- Support the current `knowledge-retrieve` skill's two retrieval shapes: text multi-hit material that can be mapped to `records[].segment.content`, and query-only graph retrieval that returns `entities`, `relationships`, `chunks`, and `references`.
- Provide explicit, predictable behavior for unsupported vector embedding: vector retrieval requires `queryVector` until a server-side embedding service is added.
- Keep old `/public/v1/search/*` APIs unchanged.

## Non-Goals

- No document import/upsert/delete/status APIs in this slice.
- No server-side query embedding unless the caller passes `queryVector`.
- No KAG planner/QA answer synthesis.
- No persistence for large result detail beyond a small in-memory `resultId` cache suitable for immediate follow-up calls.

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
- `topK`: requested maximum results, default 10.
- `filters`: metadata filters accepted and echoed in trace; first implementation does not push all arbitrary filters down to every backend.
- `labelConstraints`: optional text search labels.
- `vectorLabel`, `vectorPropertyKey`, `queryVector`, `efSearch`: vector retrieval inputs.
- `entityIds`, `entityType`, `depth`, `direction`: graph retrieval seed inputs.
- `mode`, `modes`, `returnGraph`: graph and hybrid retrieval controls. `mode=hybrid` is accepted for the skill-compatible graph flow.
- `includeReferences`, `includeChunkContent`, `onlyNeedContext`: accepted for skill-compatible graph requests; the first implementation uses them to decide whether references and chunk content are included, not to invoke answer generation.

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
- Vector: `IdxDataQueryService` with `VectorSearchQuery` per project, requiring `queryVector`.
- Graph: when seed entities are provided, use `LPGDataQueryService` with `VertexLPGRecordQuery` or `OneHopLPGRecordQuery`. When only `query` is provided, first run text search across the scoped projects to discover seed records, then expand their one-hop graph and normalize the result. This is required for the current-user graph skill flow, which sends a user question rather than internal entity ids.
- Hybrid: run selected modes, merge by chunk/reference/entity id, and rank by score.

The first implementation treats `kbIds` and `projectIds` as the same id space. icbp maps local knowledge ids to OpenSPG projects before calling OpenSPG directly.

## Error Handling

- Empty project scope returns an empty response with a clear message.
- Vector requests without `queryVector` return an empty response with message `queryVector is required until server-side embedding is configured`.
- Per-project failures are recorded in `rankTrace.warnings`; other projects still return results.
- Graph retrieval without explicit entity seeds attempts query-driven seed discovery. If no seed records are found, it returns an empty graph with message `no graph seeds found for query`.

## Testing

- Unit-test request scope resolution and topK defaults.
- Unit-test normalization from `IdxRecord` to chunk/reference output.
- Unit-test hybrid deduplication and trace generation.
- Unit-test vector missing-query-vector behavior.
- Compile the touched Maven modules.
- After container sync, verify endpoint reachability with `curl` against `release-openspg-server:8887`.

## Deployment

Build the OpenSPG server artifact from `~/workspace/openspg`. Copy the updated executable jar or compiled classes into `release-openspg-server`, restart the service, and verify `/api/kb/retrieve/text` responds.
