# TuGraph + Qdrant Backend Replacement Design

## Context

OpenSPG currently exposes two pluggable backend layers:

- `GraphStoreClient`, used for graph schema, graph writes, graph reads, and reasoner graph state.
- `SearchEngineClient`, used for index schema, record indexing, entity linking, text search, vector search, and custom search.

Neo4j is currently used in two different ways:

- As a graph store through `cloudext/impl/graph-store/neo4j`.
- As a search/vector backend through `cloudext/impl/search-engine/neo4j`.

There are also Neo4j-specific shortcuts in schema sync and project graph-store setup. The replacement must keep the upper-level APIs and builder flow stable while switching the bottom layer to TuGraph for graph storage and Qdrant for search/vector retrieval.

## Goals

- Keep existing upper-level interfaces unchanged.
- Use TuGraph as the graph-store implementation.
- Add Qdrant as a `SearchEngineClient` implementation.
- Make the search/vector backend pluggable so later vector databases can be added behind the same interface.
- Preserve current behavior for `spgTypeSearch`, text search, vector search, builder indexing, and entity linking as much as Qdrant allows.
- Remove Neo4j-only routing from default schema sync and project search URL derivation.

## Non-Goals

- Do not introduce a new public API for vector stores in this phase.
- Do not rewrite `SearchManager`, builder pipelines, or graph APIs beyond the minimum needed to route to the new drivers.
- Do not require Neo4j Cypher compatibility for `CustomSearchQuery`.
- Do not implement every future vector database now; only keep the Qdrant implementation boundaries clean enough for later drivers.

## Recommended Approach

Implement Qdrant as a new `SearchEngineClient` provider:

```text
cloudext/interface/search-engine
        ^
        |
cloudext/impl/search-engine/qdrant
```

The Qdrant driver registers with `SearchEngineClientDriverManager` under the `qdrant` URL scheme. Callers continue to use `SearchEngineClientDriverManager.getClient(searchEngineUrl)`.

TuGraph already implements `GraphStoreClient` under the `tugraph` URL scheme. The graph replacement should use that implementation through the existing `GraphStoreClientDriverManager`, not through Neo4j-specific utilities.

## URL Contract

Graph store URL:

```properties
cloudext.graphstore.url=tugraph://host:port?accessId=user&accessKey=password&graphName=default&timeout=30
```

Search engine URL:

```properties
cloudext.searchengine.url=qdrant://host:6334?scheme=http&collectionPrefix=openspg&apiKey=...&namespace=...
```

Supported Qdrant URL parameters:

- `scheme`: `http` or `https`; default `http`.
- `apiKey`: optional.
- `collectionPrefix`: optional stable prefix for collection names.
- `namespace`: optional project namespace; project-level URL construction fills it.
- `vectorDimension`: optional fallback dimension if a vector field appears before schema metadata exists.
- `distance`: optional vector distance metric; default `Cosine`.

## Qdrant Data Model

Each `IdxSchema.idxName` maps to one Qdrant collection.

Collection name:

```text
<collectionPrefix>_<namespace>_<idxName>
```

The implementation must normalize unsafe characters in collection names in one place so later vector backends can reuse the same naming policy.

Point id:

- Use `IdxRecord.docId`.
- If Qdrant requires a UUID or unsigned integer and the OpenSPG id is arbitrary text, create a deterministic UUID from `<idxName>:<docId>` and store the original `docId` in payload field `id`.

Payload:

- Store every non-vector field from `IdxRecord.fields`.
- Store `idxName`, `label`, `id`, and `namespace` as payload fields for filtering and result reconstruction.
- Preserve vector source fields only when useful for debugging; by default do not expose vector payload fields in search results.

Vectors:

- A field whose name starts with `_` and ends with `_vector` is treated as a named vector.
- Example: `_name_vector` becomes named vector `_name_vector`.
- `VectorSearchQuery.propertyKey` maps to the vector field name using the current Neo4j convention:
  - `name` -> `_name_vector`
  - `_name_vector` -> `_name_vector`
- Multiple vector fields per collection are supported through Qdrant named vectors.

## SearchEngineClient Behavior

### `alterSchema`

`alterSchema(SPGSchemaAlterCmd)` continues to use the existing `BaseIdxSearchEngineClient` conversion path.

`alterSchema(IdxSchemaAlterCmd)` in Qdrant:

- Creates a collection for each new index.
- Adds payload indexes for text and scalar fields where Qdrant supports them.
- Does not require vector fields to be declared in `IdxSchema`, because current schema conversion does not model vector dimensions.
- Uses lazy named-vector creation or collection recreation only when Qdrant requires vector configuration up front.

If Qdrant cannot add a new named vector to an existing collection without recreation, the implementation must fail with a clear error message rather than silently dropping vectors.

### `manipulateRecord`

For upserts:

- Convert each `IdxRecord` into one Qdrant point.
- Extract named vectors from `_xxx_vector` fields.
- Store remaining fields in payload.
- Create collection lazily if it does not exist and enough vector dimension information is available.

For deletes:

- Resolve OpenSPG `docId` to the deterministic Qdrant point id.
- Delete points from the matching collection.

### `mGet`

Fetch points by ids from the requested collection and convert them back to `IdxRecord`.

### `search`

`MatchQuery`:

- Convert to Qdrant payload filtering.
- Used by `spgTypeSearch` and entity linking for fields such as `id`, `name`, `alias`, and `stdId`.

`QueryGroup`:

- `AND` maps to filter `must`.
- `OR` maps to filter `should`.
- `NOT` maps to filter `must_not`.

`FullTextSearchQuery`:

- Use Qdrant text payload index when available.
- Apply label constraints as payload filters.
- If full-text support is unavailable in the target Qdrant version/client, use a documented fallback based on scroll plus client-side contains matching with a result-size guard.

`VectorSearchQuery`:

- Search the collection from `SearchRequest.indexName` when present.
- If `indexName` is absent, search across collections and merge by score.
- Use `label` as a payload filter when present.
- Use `propertyKey` to select the named vector.
- Respect `size` as top-k.
- Treat `efSearch` as an optional backend hint.

`CustomSearchQuery`:

- Interpret the query string as Qdrant JSON filter/search request.
- Do not support Neo4j Cypher in Qdrant mode.
- Return a clear validation error for invalid JSON.

## Schema Sync Changes

Current `spring-schema.xml` routes `GRAPH` to `Neo4jSyncer`, which bypasses the generic graph-store interface for Neo4j schema initialization. Replace this with generic syncers:

```xml
<entry key="GRAPH" value-ref="graphStorageSyncer"/>
<entry key="SEARCH_ENGINE" value-ref="searchEngineSyncer"/>
```

`Neo4jSyncer` can remain for backward compatibility, but it should no longer be the default graph syncer.

`GraphStorageSyncer` must use the project graph-store URL, not only the global app URL, so per-project TuGraph graph names are honored.

`SearchEngineSyncer` must use the project search-engine URL, not only the global app URL, so per-project Qdrant namespace/collection naming is honored.

## Project URL Changes

`ProjectManagerImpl.getSearchEngineUrl` currently returns the graph-store URL directly when the graph-store scheme is `neo4j`. For the new default, search URL resolution should always derive from `cloudext.searchengine.url` plus project namespace.

Neo4j database create/drop logic must remain guarded by `neo4j://`. For non-Neo4j graph-store URLs, project creation/deletion should skip Neo4j admin operations.

`GraphStoreUrlUtils` should either be generalized or extended with a search URL helper that can fill project `namespace` for Qdrant without importing Neo4j constants.

## Builder and KAG Writer Impact

`BuilderIndexProcessor` already writes through `SearchEngineClient`, so Qdrant support mainly depends on `manipulateRecord`.

`SearchBasedLinking` uses `getIdxNameConvertor`, `MatchQuery`, and score thresholds. Qdrant must provide an `IdxNameConvertor` and stable scores for payload-match searches.

`KagWriterAsyncTask` uses `Neo4jSinkWriter`, but the writer obtains the actual graph client through `GraphStoreClientDriverManager`. The class name can remain initially, but its behavior must work with `tugraph://` URLs. If TuGraph does not support adjacent vertex upsert for edges, the writer must either write vertices before edges or call edge upsert with `upsertAdjacentVertices=false`.

## TuGraph Gaps To Verify

Before claiming Neo4j graph replacement is complete, verify:

- Schema creation for vertex and edge types.
- Schema alter for adding and dropping fields.
- Vertex upsert and delete.
- Edge upsert and delete.
- Single vertex query, batch vertex query, scan, and one-hop query.
- Reasoner graph-state reads via `CloudExtGraphState`.
- PageRank behavior. TuGraph currently throws unsupported for `runPageRank`, so the Graph API PageRank endpoint either needs a TuGraph implementation or a documented unsupported response.

## Testing

Unit tests:

- Qdrant URL parsing and option defaults.
- Collection name conversion.
- Vector field detection and property-key-to-vector-name conversion.
- `IdxRecord` to Qdrant point conversion.
- Qdrant result to `IdxRecord` conversion.
- Query conversion for `MatchQuery`, `QueryGroup`, `FullTextSearchQuery`, `VectorSearchQuery`, and invalid `CustomSearchQuery`.
- Project search URL derivation for `qdrant://`.
- Schema syncer map defaults.

Integration tests:

- Mocked Qdrant HTTP/client tests for create collection, upsert, delete, mGet, payload search, and vector search.
- Optional local container test with a real Qdrant service once docker-compose includes it.
- Existing graph-store tests against TuGraph where available.

Manual verification:

- Create project with TuGraph + Qdrant defaults.
- Publish schema.
- Run builder flow that creates vector fields.
- Verify `/public/v1/search/spgType`.
- Verify `/public/v1/search/text`.
- Verify `/public/v1/search/vector`.
- Verify graph query APIs and reasoner paths.

## Rollout

1. Add Qdrant module without changing defaults.
2. Switch schema sync to generic graph/search syncers.
3. Update project URL derivation and Neo4j guards.
4. Switch default local/release configuration to TuGraph + Qdrant.
5. Add docker-compose Qdrant service if local/release deployments need it.
6. Keep Neo4j modules available for backward compatibility until explicitly removed.

## Open Decisions

- Choose Qdrant Java integration style: official Java client if Java 8 compatible, otherwise HTTP/Forest client consistent with the Elasticsearch implementation.
- Decide whether TuGraph PageRank must be implemented in this phase or can return a clear unsupported response.
- Decide whether text search fallback is acceptable for production or requires a Qdrant version with text indexes.

