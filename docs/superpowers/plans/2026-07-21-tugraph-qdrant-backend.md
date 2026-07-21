# TuGraph + Qdrant Backend Replacement Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace Neo4j as the default backend with TuGraph for graph storage and Qdrant for pluggable search/vector retrieval while keeping existing OpenSPG graph and search interfaces stable.

**Architecture:** Keep `GraphStoreClient` and `SearchEngineClient` as the stable extension points. Add a Qdrant `SearchEngineClient` implementation using Forest HTTP clients, route schema sync through generic graph/search syncers, and keep TuGraph access through the existing `GraphStoreClientDriverManager`.

**Tech Stack:** Java 8, Maven, Spring XML, Forest HTTP client, Fastjson/Gson utilities, existing OpenSPG cloudext driver managers.

---

## File Structure

- Create `cloudext/impl/search-engine/qdrant/pom.xml`: Qdrant module Maven definition.
- Create `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/QdrantConstants.java`: URL parameter names, Forest variable names, payload keys, vector naming constants.
- Create `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/QdrantSearchClientDriver.java`: `qdrant` scheme driver registration.
- Create `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/QdrantSearchClient.java`: `SearchEngineClient` implementation.
- Create `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/client/QdrantCollectionClient.java`: Forest collection/index API.
- Create `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/client/QdrantPointClient.java`: Forest point upsert/delete/get/search/scroll API.
- Create `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/model/*.java`: small request/response DTOs for Qdrant HTTP payloads.
- Create `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/util/*.java`: URL parsing, collection naming, vector field detection, query conversion, record conversion.
- Modify `cloudext/pom.xml`: include `impl/search-engine/qdrant`.
- Modify `pom.xml`: add dependency management entry for `cloudext-impl-search-engine-qdrant`.
- Modify `cloudext/interface/search-engine/src/main/resources/META-INF/services/com.antgroup.openspg.cloudext.interfaces.searchengine.SearchEngineClientDriver`: register Qdrant driver.
- Modify modules that package search implementations: `server/core/schema/service/pom.xml`, `builder/core/pom.xml`, and any runtime module that needs Qdrant on classpath.
- Modify `server/core/schema/service/src/main/resources/spring/spring-schema.xml`: route schema sync through generic graph/search syncers.
- Modify `server/core/schema/service/src/main/java/com/antgroup/openspg/server/core/schema/service/alter/sync/GraphStorageSyncer.java`: use project graph-store URL.
- Modify `server/core/schema/service/src/main/java/com/antgroup/openspg/server/core/schema/service/alter/sync/SearchEngineSyncer.java`: use project search-engine URL.
- Modify `server/common/service/src/main/java/com/antgroup/openspg/server/common/service/project/GraphStoreUrlUtils.java`: generalize search URL namespace derivation for Qdrant.
- Modify `server/biz/common/src/main/java/com/antgroup/openspg/server/biz/common/impl/ProjectManagerImpl.java`: remove Neo4j search URL shortcut and guard Neo4j admin paths.
- Modify default configs and compose files only after the driver works: `application-default.properties`, `dev/release/docker-compose*.yml`, `dev/test/docker-compose.yml`.

---

### Task 1: Register Qdrant Module Skeleton

**Files:**
- Modify: `cloudext/pom.xml`
- Modify: `pom.xml`
- Create: `cloudext/impl/search-engine/qdrant/pom.xml`
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/QdrantConstants.java`
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/QdrantSearchClientDriver.java`
- Modify: `cloudext/interface/search-engine/src/main/resources/META-INF/services/com.antgroup.openspg.cloudext.interfaces.searchengine.SearchEngineClientDriver`

- [ ] **Step 1: Add the failing module registration expectation**

Run:

```bash
mvn -pl cloudext/impl/search-engine/qdrant -am test -DskipTests
```

Expected: FAIL because `cloudext/impl/search-engine/qdrant/pom.xml` does not exist.

- [ ] **Step 2: Create the Qdrant module POM**

Create `cloudext/impl/search-engine/qdrant/pom.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
     xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <parent>
    <groupId>com.antgroup.openspg.cloudext</groupId>
    <artifactId>cloudext-parent</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <relativePath>../../../pom.xml</relativePath>
  </parent>

  <artifactId>cloudext-impl-search-engine-qdrant</artifactId>

  <dependencies>
    <dependency>
      <groupId>com.antgroup.openspg.cloudext</groupId>
      <artifactId>cloudext-interface-search-engine</artifactId>
    </dependency>
    <dependency>
      <groupId>com.antgroup.openspg</groupId>
      <artifactId>common-util</artifactId>
    </dependency>
    <dependency>
      <groupId>com.alibaba</groupId>
      <artifactId>fastjson</artifactId>
    </dependency>
    <dependency>
      <groupId>com.dtflys.forest</groupId>
      <artifactId>forest-core</artifactId>
    </dependency>
  </dependencies>
</project>
```

- [ ] **Step 3: Add the module to Maven aggregation**

In `cloudext/pom.xml`, add:

```xml
<module>impl/search-engine/qdrant</module>
```

Place it after `impl/search-engine/neo4j` or next to the other search-engine modules.

In root `pom.xml` dependency management, add:

```xml
<dependency>
  <groupId>com.antgroup.openspg.cloudext</groupId>
  <artifactId>cloudext-impl-search-engine-qdrant</artifactId>
  <version>${project.version}</version>
</dependency>
```

Place it next to the existing `cloudext-impl-search-engine-neo4j` entry.

- [ ] **Step 4: Create constants and driver**

Create `QdrantConstants.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant;

public final class QdrantConstants {

  public static final String SCHEME = "qdrant";
  public static final String HTTP_SCHEME = "scheme";
  public static final String API_KEY = "apiKey";
  public static final String COLLECTION_PREFIX = "collectionPrefix";
  public static final String NAMESPACE = "namespace";
  public static final String VECTOR_DIMENSION = "vectorDimension";
  public static final String DISTANCE = "distance";

  public static final String FOREST_SCHEME = "qdrant_scheme";
  public static final String FOREST_HOST = "qdrant_host";
  public static final String FOREST_PORT = "qdrant_port";
  public static final String FOREST_API_KEY = "qdrant_api_key";

  public static final String DEFAULT_HTTP_SCHEME = "http";
  public static final String DEFAULT_DISTANCE = "Cosine";
  public static final String DEFAULT_COLLECTION_PREFIX = "openspg";

  public static final String ID = "id";
  public static final String IDX_NAME = "idxName";
  public static final String LABEL = "label";
  public static final String SCORE = "score";
  public static final String VECTOR_SUFFIX = "_vector";

  private QdrantConstants() {}
}
```

Create `QdrantSearchClientDriver.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant;

import com.antgroup.openspg.cloudext.interfaces.searchengine.SearchEngineClient;
import com.antgroup.openspg.cloudext.interfaces.searchengine.SearchEngineClientDriver;
import com.antgroup.openspg.cloudext.interfaces.searchengine.SearchEngineClientDriverManager;
import com.antgroup.openspg.common.util.cloudext.CachedCloudExtClientDriver;

public class QdrantSearchClientDriver extends CachedCloudExtClientDriver<SearchEngineClient>
    implements SearchEngineClientDriver {

  static {
    SearchEngineClientDriverManager.registerDriver(new QdrantSearchClientDriver());
  }

  @Override
  public String driverScheme() {
    return QdrantConstants.SCHEME;
  }

  @Override
  protected SearchEngineClient innerConnect(String connInfo) {
    return new QdrantSearchClient(connInfo);
  }
}
```

For this step, create a minimal `QdrantSearchClient.java` that compiles and throws unsupported methods:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant;

import com.antgroup.openspg.cloudext.interfaces.searchengine.BaseIdxSearchEngineClient;
import com.antgroup.openspg.cloudext.interfaces.searchengine.IdxNameConvertor;
import com.antgroup.openspg.cloudext.interfaces.searchengine.cmd.IdxGetQuery;
import com.antgroup.openspg.cloudext.interfaces.searchengine.cmd.IdxRecordManipulateCmd;
import com.antgroup.openspg.cloudext.interfaces.searchengine.cmd.IdxSchemaAlterCmd;
import com.antgroup.openspg.cloudext.interfaces.searchengine.impl.DefaultIdxNameConvertor;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecord;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.schema.IdxSchema;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.SearchRequest;
import java.util.List;

public class QdrantSearchClient extends BaseIdxSearchEngineClient {

  private final String connUrl;
  private final IdxNameConvertor idxNameConvertor = new DefaultIdxNameConvertor();

  public QdrantSearchClient(String connUrl) {
    this.connUrl = connUrl;
  }

  @Override
  public List<IdxSchema> querySchema() {
    throw new UnsupportedOperationException("querySchema is not implemented yet for " + connUrl);
  }

  @Override
  public int alterSchema(IdxSchemaAlterCmd cmd) {
    throw new UnsupportedOperationException("alterSchema is not implemented yet for " + connUrl);
  }

  @Override
  public int manipulateRecord(IdxRecordManipulateCmd cmd) {
    throw new UnsupportedOperationException("manipulateRecord is not implemented yet for " + connUrl);
  }

  @Override
  public void close() {}

  @Override
  public IdxNameConvertor getIdxNameConvertor() {
    return idxNameConvertor;
  }

  @Override
  public List<IdxRecord> mGet(IdxGetQuery query) {
    throw new UnsupportedOperationException("mGet is not implemented yet for " + connUrl);
  }

  @Override
  public List<IdxRecord> search(SearchRequest request) {
    throw new UnsupportedOperationException("search is not implemented yet for " + connUrl);
  }
}
```

- [ ] **Step 5: Register the driver in ServiceLoader metadata**

Append this line to `cloudext/interface/search-engine/src/main/resources/META-INF/services/com.antgroup.openspg.cloudext.interfaces.searchengine.SearchEngineClientDriver`:

```text
com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantSearchClientDriver
```

- [ ] **Step 6: Run compile**

Run:

```bash
mvn -pl cloudext/impl/search-engine/qdrant -am test -DskipTests
```

Expected: PASS.

- [ ] **Step 7: Commit**

```bash
git add pom.xml cloudext/pom.xml cloudext/interface/search-engine/src/main/resources/META-INF/services/com.antgroup.openspg.cloudext.interfaces.searchengine.SearchEngineClientDriver cloudext/impl/search-engine/qdrant
git commit -m "feat: add qdrant search engine module"
```

---

### Task 2: Add Qdrant URL and Naming Utilities

**Files:**
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/util/QdrantConfig.java`
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/util/QdrantCollectionNameUtils.java`
- Create: `cloudext/impl/search-engine/qdrant/src/test/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/util/QdrantConfigTest.java`
- Create: `cloudext/impl/search-engine/qdrant/src/test/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/util/QdrantCollectionNameUtilsTest.java`

- [ ] **Step 1: Write failing tests**

Create `QdrantConfigTest.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util;

import org.junit.Assert;
import org.junit.Test;

public class QdrantConfigTest {

  @Test
  public void parseUrlWithDefaults() {
    QdrantConfig config = QdrantConfig.parse("qdrant://localhost:6333");
    Assert.assertEquals("http", config.getHttpScheme());
    Assert.assertEquals("localhost", config.getHost());
    Assert.assertEquals(6333, config.getPort());
    Assert.assertEquals("openspg", config.getCollectionPrefix());
    Assert.assertEquals("Cosine", config.getDistance());
    Assert.assertNull(config.getNamespace());
    Assert.assertNull(config.getApiKey());
    Assert.assertNull(config.getVectorDimension());
  }

  @Test
  public void parseUrlWithOptions() {
    QdrantConfig config =
        QdrantConfig.parse(
            "qdrant://qdrant:6333?scheme=https&collectionPrefix=kg&namespace=SmartIMS&apiKey=secret&vectorDimension=1536&distance=Dot");
    Assert.assertEquals("https", config.getHttpScheme());
    Assert.assertEquals("qdrant", config.getHost());
    Assert.assertEquals(6333, config.getPort());
    Assert.assertEquals("kg", config.getCollectionPrefix());
    Assert.assertEquals("SmartIMS", config.getNamespace());
    Assert.assertEquals("secret", config.getApiKey());
    Assert.assertEquals(Integer.valueOf(1536), config.getVectorDimension());
    Assert.assertEquals("Dot", config.getDistance());
  }
}
```

Create `QdrantCollectionNameUtilsTest.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util;

import org.junit.Assert;
import org.junit.Test;

public class QdrantCollectionNameUtilsTest {

  @Test
  public void normalizeCollectionName() {
    String actual = QdrantCollectionNameUtils.toCollectionName("openspg", "SmartIMS", "Index._Chunk");
    Assert.assertEquals("openspg_smartims_index__chunk", actual);
  }

  @Test
  public void omitBlankNamespace() {
    String actual = QdrantCollectionNameUtils.toCollectionName("openspg", null, "Person");
    Assert.assertEquals("openspg_person", actual);
  }
}
```

- [ ] **Step 2: Run tests to verify failure**

Run:

```bash
mvn -pl cloudext/impl/search-engine/qdrant -Dtest=QdrantConfigTest,QdrantCollectionNameUtilsTest test
```

Expected: FAIL because `QdrantConfig` and `QdrantCollectionNameUtils` do not exist.

- [ ] **Step 3: Implement config parsing**

Create `QdrantConfig.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util;

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants;
import com.antgroup.openspg.common.util.StringUtils;
import lombok.Getter;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

@Getter
public class QdrantConfig {

  private final String connUrl;
  private final String httpScheme;
  private final String host;
  private final int port;
  private final String apiKey;
  private final String collectionPrefix;
  private final String namespace;
  private final Integer vectorDimension;
  private final String distance;

  private QdrantConfig(
      String connUrl,
      String httpScheme,
      String host,
      int port,
      String apiKey,
      String collectionPrefix,
      String namespace,
      Integer vectorDimension,
      String distance) {
    this.connUrl = connUrl;
    this.httpScheme = httpScheme;
    this.host = host;
    this.port = port;
    this.apiKey = apiKey;
    this.collectionPrefix = collectionPrefix;
    this.namespace = namespace;
    this.vectorDimension = vectorDimension;
    this.distance = distance;
  }

  public static QdrantConfig parse(String connUrl) {
    UriComponents uri = UriComponentsBuilder.fromUriString(connUrl).build();
    String httpScheme = firstOrDefault(uri, QdrantConstants.HTTP_SCHEME, QdrantConstants.DEFAULT_HTTP_SCHEME);
    String collectionPrefix =
        firstOrDefault(uri, QdrantConstants.COLLECTION_PREFIX, QdrantConstants.DEFAULT_COLLECTION_PREFIX);
    String distance = firstOrDefault(uri, QdrantConstants.DISTANCE, QdrantConstants.DEFAULT_DISTANCE);
    String dimensionValue = uri.getQueryParams().getFirst(QdrantConstants.VECTOR_DIMENSION);
    Integer vectorDimension = StringUtils.isBlank(dimensionValue) ? null : Integer.valueOf(dimensionValue);
    return new QdrantConfig(
        connUrl,
        httpScheme,
        uri.getHost(),
        uri.getPort() >= 0 ? uri.getPort() : 6333,
        uri.getQueryParams().getFirst(QdrantConstants.API_KEY),
        collectionPrefix,
        uri.getQueryParams().getFirst(QdrantConstants.NAMESPACE),
        vectorDimension,
        distance);
  }

  private static String firstOrDefault(UriComponents uri, String key, String defaultValue) {
    String value = uri.getQueryParams().getFirst(key);
    return StringUtils.isBlank(value) ? defaultValue : value;
  }
}
```

- [ ] **Step 4: Implement collection name conversion**

Create `QdrantCollectionNameUtils.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util;

import com.antgroup.openspg.common.util.StringUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class QdrantCollectionNameUtils {

  private QdrantCollectionNameUtils() {}

  public static String toCollectionName(String prefix, String namespace, String idxName) {
    List<String> parts = new ArrayList<>();
    if (StringUtils.isNotBlank(prefix)) {
      parts.add(prefix);
    }
    if (StringUtils.isNotBlank(namespace)) {
      parts.add(namespace);
    }
    parts.add(idxName);
    return normalize(String.join("_", parts));
  }

  private static String normalize(String value) {
    return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "_");
  }
}
```

- [ ] **Step 5: Run tests**

Run:

```bash
mvn -pl cloudext/impl/search-engine/qdrant -Dtest=QdrantConfigTest,QdrantCollectionNameUtilsTest test
```

Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add cloudext/impl/search-engine/qdrant/src/main/java cloudext/impl/search-engine/qdrant/src/test/java
git commit -m "feat: add qdrant config utilities"
```

---

### Task 3: Add Vector and Record Conversion Utilities

**Files:**
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/model/QdrantPoint.java`
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/util/QdrantVectorUtils.java`
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/util/QdrantPointIdUtils.java`
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/util/QdrantRecordConvertor.java`
- Create: `cloudext/impl/search-engine/qdrant/src/test/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/util/QdrantRecordConvertorTest.java`

- [ ] **Step 1: Write failing record conversion tests**

Create `QdrantRecordConvertorTest.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util;

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantPoint;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecord;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.junit.Assert;
import org.junit.Test;

public class QdrantRecordConvertorTest {

  @Test
  public void convertRecordToPointWithNamedVector() {
    Map<String, Object> fields = new HashMap<>();
    fields.put("name", "Alice");
    fields.put("_name_vector", Arrays.asList(0.1D, 0.2D));
    IdxRecord record = new IdxRecord("Person", "alice-1", 0.0D, fields);

    QdrantPoint point = QdrantRecordConvertor.toPoint(record, "SmartIMS");

    Assert.assertEquals(QdrantPointIdUtils.toPointId("Person", "alice-1"), point.getId());
    Assert.assertEquals("alice-1", point.getPayload().get("id"));
    Assert.assertEquals("Person", point.getPayload().get("idxName"));
    Assert.assertEquals("SmartIMS", point.getPayload().get("namespace"));
    Assert.assertEquals("Alice", point.getPayload().get("name"));
    Assert.assertFalse(point.getPayload().containsKey("_name_vector"));
    Assert.assertArrayEquals(new float[] {0.1F, 0.2F}, point.getVectors().get("_name_vector"), 0.0001F);
  }

  @Test
  public void propertyKeyToVectorName() {
    Assert.assertEquals("_name_vector", QdrantVectorUtils.toVectorName("name"));
    Assert.assertEquals("_name_vector", QdrantVectorUtils.toVectorName("_name_vector"));
  }
}
```

- [ ] **Step 2: Run test to verify failure**

Run:

```bash
mvn -pl cloudext/impl/search-engine/qdrant -Dtest=QdrantRecordConvertorTest test
```

Expected: FAIL because conversion classes do not exist.

- [ ] **Step 3: Implement Qdrant point model**

Create `QdrantPoint.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class QdrantPoint {

  private final String id;
  private final Map<String, Object> payload;
  private final Map<String, float[]> vectors;
}
```

- [ ] **Step 4: Implement vector and id utilities**

Create `QdrantVectorUtils.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util;

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants;

public final class QdrantVectorUtils {

  private QdrantVectorUtils() {}

  public static boolean isVectorField(String fieldName) {
    return fieldName != null
        && fieldName.startsWith("_")
        && fieldName.endsWith(QdrantConstants.VECTOR_SUFFIX);
  }

  public static String toVectorName(String propertyKey) {
    if (isVectorField(propertyKey)) {
      return propertyKey;
    }
    return "_" + propertyKey + QdrantConstants.VECTOR_SUFFIX;
  }
}
```

Create `QdrantPointIdUtils.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public final class QdrantPointIdUtils {

  private QdrantPointIdUtils() {}

  public static String toPointId(String idxName, String docId) {
    return UUID.nameUUIDFromBytes((idxName + ":" + docId).getBytes(StandardCharsets.UTF_8)).toString();
  }
}
```

- [ ] **Step 5: Implement record conversion**

Create `QdrantRecordConvertor.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util;

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantPoint;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecord;
import java.lang.reflect.Array;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class QdrantRecordConvertor {

  private QdrantRecordConvertor() {}

  public static QdrantPoint toPoint(IdxRecord record, String namespace) {
    Map<String, Object> payload = new HashMap<>();
    Map<String, float[]> vectors = new HashMap<>();
    payload.put(QdrantConstants.ID, record.getDocId());
    payload.put(QdrantConstants.IDX_NAME, record.getIdxName());
    payload.put(QdrantConstants.LABEL, record.getLabel());
    payload.put(QdrantConstants.NAMESPACE, namespace);
    for (Map.Entry<String, Object> entry : record.getFields().entrySet()) {
      if (QdrantVectorUtils.isVectorField(entry.getKey())) {
        vectors.put(entry.getKey(), toFloatArray(entry.getValue()));
      } else {
        payload.put(entry.getKey(), entry.getValue());
      }
    }
    return new QdrantPoint(
        QdrantPointIdUtils.toPointId(record.getIdxName(), record.getDocId()), payload, vectors);
  }

  private static float[] toFloatArray(Object value) {
    if (value instanceof float[]) {
      return (float[]) value;
    }
    if (value instanceof double[]) {
      double[] doubleArray = (double[]) value;
      float[] result = new float[doubleArray.length];
      for (int i = 0; i < doubleArray.length; i++) {
        result[i] = (float) doubleArray[i];
      }
      return result;
    }
    if (value instanceof List) {
      List<?> list = (List<?>) value;
      float[] result = new float[list.size()];
      for (int i = 0; i < list.size(); i++) {
        result[i] = ((Number) list.get(i)).floatValue();
      }
      return result;
    }
    if (value != null && value.getClass().isArray()) {
      int length = Array.getLength(value);
      float[] result = new float[length];
      for (int i = 0; i < length; i++) {
        result[i] = ((Number) Array.get(value, i)).floatValue();
      }
      return result;
    }
    throw new IllegalArgumentException("unsupported vector value type: " + value);
  }
}
```

- [ ] **Step 6: Run tests**

Run:

```bash
mvn -pl cloudext/impl/search-engine/qdrant -Dtest=QdrantRecordConvertorTest test
```

Expected: PASS.

- [ ] **Step 7: Commit**

```bash
git add cloudext/impl/search-engine/qdrant/src/main/java cloudext/impl/search-engine/qdrant/src/test/java
git commit -m "feat: add qdrant record conversion"
```

---

### Task 4: Add Qdrant HTTP Client DTOs and Forest Interfaces

**Files:**
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/client/QdrantCollectionClient.java`
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/client/QdrantPointClient.java`
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/model/QdrantCreateCollectionRequest.java`
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/model/QdrantUpsertRequest.java`
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/model/QdrantSearchRequest.java`
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/model/QdrantFilter.java`
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/model/QdrantMatch.java`
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/model/QdrantFieldCondition.java`

- [ ] **Step 1: Create collection request DTO**

Create `QdrantCreateCollectionRequest.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class QdrantCreateCollectionRequest {

  private final Map<String, VectorConfig> vectors;

  @Getter
  @AllArgsConstructor
  public static class VectorConfig {
    private final int size;
    private final String distance;
  }
}
```

- [ ] **Step 2: Create point/search DTOs**

Create `QdrantUpsertRequest.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class QdrantUpsertRequest {

  private final List<PointStruct> points;

  @Getter
  @AllArgsConstructor
  public static class PointStruct {
    private final String id;
    private final Object vector;
    private final Object payload;
  }
}
```

Create `QdrantSearchRequest.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class QdrantSearchRequest {

  private final Object vector;
  private final QdrantFilter filter;
  private final int limit;
  private final boolean with_payload;
}
```

- [ ] **Step 3: Create filter DTOs**

Create `QdrantFilter.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class QdrantFilter {

  private final List<QdrantFieldCondition> must;
  private final List<QdrantFieldCondition> should;
  private final List<QdrantFieldCondition> must_not;
}
```

Create `QdrantMatch.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class QdrantMatch {

  private final Object value;
  private final String text;

  public static QdrantMatch value(Object value) {
    return new QdrantMatch(value, null);
  }

  public static QdrantMatch text(String text) {
    return new QdrantMatch(null, text);
  }
}
```

Create `QdrantFieldCondition.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class QdrantFieldCondition {

  private final String key;
  private final QdrantMatch match;
}
```

- [ ] **Step 4: Create Forest clients**

Create `QdrantCollectionClient.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.client;

import static com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants.FOREST_HOST;
import static com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants.FOREST_PORT;
import static com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants.FOREST_SCHEME;

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantCreateCollectionRequest;
import com.dtflys.forest.annotation.Address;
import com.dtflys.forest.annotation.Delete;
import com.dtflys.forest.annotation.Get;
import com.dtflys.forest.annotation.JSONBody;
import com.dtflys.forest.annotation.Put;
import com.dtflys.forest.annotation.Var;
import com.dtflys.forest.http.ForestResponse;

@Address(scheme = FOREST_SCHEME, host = FOREST_HOST, port = FOREST_PORT)
public interface QdrantCollectionClient {

  @Get(value = "/collections")
  ForestResponse<String> listCollections();

  @Get(value = "/collections/{collectionName}")
  ForestResponse<String> getCollection(@Var("collectionName") String collectionName);

  @Put(value = "/collections/{collectionName}")
  ForestResponse<String> createCollection(
      @Var("collectionName") String collectionName,
      @JSONBody QdrantCreateCollectionRequest request);

  @Delete(value = "/collections/{collectionName}")
  ForestResponse<String> deleteCollection(@Var("collectionName") String collectionName);
}
```

Create `QdrantPointClient.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.client;

import static com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants.FOREST_HOST;
import static com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants.FOREST_PORT;
import static com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants.FOREST_SCHEME;

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantSearchRequest;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantUpsertRequest;
import com.dtflys.forest.annotation.Address;
import com.dtflys.forest.annotation.JSONBody;
import com.dtflys.forest.annotation.Post;
import com.dtflys.forest.annotation.Var;
import com.dtflys.forest.http.ForestResponse;
import java.util.List;
import java.util.Map;

@Address(scheme = FOREST_SCHEME, host = FOREST_HOST, port = FOREST_PORT)
public interface QdrantPointClient {

  @Post(value = "/collections/{collectionName}/points?wait=true")
  ForestResponse<String> upsert(
      @Var("collectionName") String collectionName, @JSONBody QdrantUpsertRequest request);

  @Post(value = "/collections/{collectionName}/points/delete?wait=true")
  ForestResponse<String> delete(
      @Var("collectionName") String collectionName, @JSONBody(name = "points") List<String> pointIds);

  @Post(value = "/collections/{collectionName}/points")
  ForestResponse<String> get(
      @Var("collectionName") String collectionName,
      @JSONBody(name = "ids") List<String> pointIds,
      @JSONBody(name = "with_payload") boolean withPayload);

  @Post(value = "/collections/{collectionName}/points/search")
  ForestResponse<String> search(
      @Var("collectionName") String collectionName, @JSONBody QdrantSearchRequest request);

  @Post(value = "/collections/{collectionName}/points/scroll")
  ForestResponse<String> scroll(
      @Var("collectionName") String collectionName, @JSONBody Map<String, Object> request);
}
```

- [ ] **Step 5: Compile**

Run:

```bash
mvn -pl cloudext/impl/search-engine/qdrant -am test -DskipTests
```

Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add cloudext/impl/search-engine/qdrant/src/main/java
git commit -m "feat: add qdrant http client models"
```

---

### Task 5: Implement Query Conversion

**Files:**
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/util/QdrantQueryConvertor.java`
- Create: `cloudext/impl/search-engine/qdrant/src/test/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/util/QdrantQueryConvertorTest.java`

- [ ] **Step 1: Write failing query conversion tests**

Create `QdrantQueryConvertorTest.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util;

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantFilter;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.MatchQuery;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.OperatorType;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.QueryGroup;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;

public class QdrantQueryConvertorTest {

  @Test
  public void matchQueryConvertsToMustFilter() {
    QdrantFilter filter = QdrantQueryConvertor.toFilter(new MatchQuery("name", "Alice"));
    Assert.assertEquals(1, filter.getMust().size());
    Assert.assertEquals("name", filter.getMust().get(0).getKey());
    Assert.assertEquals("Alice", filter.getMust().get(0).getMatch().getValue());
  }

  @Test
  public void orQueryConvertsToShouldFilter() {
    QueryGroup query =
        new QueryGroup(
            Lists.newArrayList(new MatchQuery("id", "1"), new MatchQuery("name", "Alice")),
            OperatorType.OR);
    QdrantFilter filter = QdrantQueryConvertor.toFilter(query);
    Assert.assertEquals(2, filter.getShould().size());
    Assert.assertTrue(filter.getMust().isEmpty());
  }
}
```

- [ ] **Step 2: Run test to verify failure**

Run:

```bash
mvn -pl cloudext/impl/search-engine/qdrant -Dtest=QdrantQueryConvertorTest test
```

Expected: FAIL because `QdrantQueryConvertor` does not exist.

- [ ] **Step 3: Implement query conversion**

Create `QdrantQueryConvertor.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util;

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantFieldCondition;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantFilter;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.model.QdrantMatch;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.BaseQuery;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.MatchQuery;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.request.query.QueryGroup;
import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;

public final class QdrantQueryConvertor {

  private QdrantQueryConvertor() {}

  public static QdrantFilter toFilter(BaseQuery query) {
    if (query == null) {
      return emptyFilter();
    }
    if (query instanceof MatchQuery) {
      return new QdrantFilter(Lists.newArrayList(toCondition((MatchQuery) query)), Collections.emptyList(), Collections.emptyList());
    }
    if (query instanceof QueryGroup) {
      return toGroupFilter((QueryGroup) query);
    }
    throw new IllegalArgumentException("unsupported qdrant filter query: " + query.getClass().getName());
  }

  private static QdrantFilter toGroupFilter(QueryGroup queryGroup) {
    List<QdrantFieldCondition> conditions = Lists.newArrayList();
    for (BaseQuery query : queryGroup.getQueries()) {
      if (!(query instanceof MatchQuery)) {
        throw new IllegalArgumentException("nested non-match query is not supported for qdrant filter");
      }
      conditions.add(toCondition((MatchQuery) query));
    }
    switch (queryGroup.getOperator()) {
      case AND:
        return new QdrantFilter(conditions, Collections.emptyList(), Collections.emptyList());
      case NOT:
        return new QdrantFilter(Collections.emptyList(), Collections.emptyList(), conditions);
      case OR:
      default:
        return new QdrantFilter(Collections.emptyList(), conditions, Collections.emptyList());
    }
  }

  private static QdrantFieldCondition toCondition(MatchQuery query) {
    return new QdrantFieldCondition(query.getName(), QdrantMatch.value(query.getValue()));
  }

  private static QdrantFilter emptyFilter() {
    return new QdrantFilter(Collections.emptyList(), Collections.emptyList(), Collections.emptyList());
  }
}
```

- [ ] **Step 4: Run tests**

Run:

```bash
mvn -pl cloudext/impl/search-engine/qdrant -Dtest=QdrantQueryConvertorTest test
```

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add cloudext/impl/search-engine/qdrant/src/main/java cloudext/impl/search-engine/qdrant/src/test/java
git commit -m "feat: add qdrant query conversion"
```

---

### Task 6: Implement QdrantSearchClient Schema and Record Writes

**Files:**
- Modify: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/QdrantSearchClient.java`
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/util/QdrantForestConfig.java`

- [ ] **Step 1: Add Forest configuration helper**

Create `QdrantForestConfig.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util;

import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants;
import com.dtflys.forest.Forest;
import com.dtflys.forest.config.ForestConfiguration;
import java.util.concurrent.TimeUnit;

public final class QdrantForestConfig {

  private QdrantForestConfig() {}

  public static void apply(QdrantConfig config) {
    ForestConfiguration configuration = Forest.config();
    configuration.setVariableValue(QdrantConstants.FOREST_SCHEME, config.getHttpScheme());
    configuration.setVariableValue(QdrantConstants.FOREST_HOST, config.getHost());
    configuration.setVariableValue(QdrantConstants.FOREST_PORT, config.getPort());
    configuration.setVariableValue(QdrantConstants.FOREST_API_KEY, config.getApiKey());
    configuration.setReadTimeout(30, TimeUnit.SECONDS);
    configuration.setLogEnabled(false);
    configuration.setBackendName("httpclient");
  }
}
```

- [ ] **Step 2: Replace the minimal QdrantSearchClient implementation**

Update `QdrantSearchClient.java` with constructor fields and schema/write methods:

```java
private final QdrantConfig config;
private final QdrantCollectionClient collectionClient;
private final QdrantPointClient pointClient;
private final IdxNameConvertor idxNameConvertor = new DefaultIdxNameConvertor();

public QdrantSearchClient(String connUrl) {
  this.config = QdrantConfig.parse(connUrl);
  QdrantForestConfig.apply(config);
  this.collectionClient = Forest.client(QdrantCollectionClient.class);
  this.pointClient = Forest.client(QdrantPointClient.class);
}
```

Implement:

```java
@Override
public List<IdxSchema> querySchema() {
  return Collections.emptyList();
}

@Override
public int alterSchema(IdxSchemaAlterCmd cmd) {
  return 0;
}

@Override
public int manipulateRecord(IdxRecordManipulateCmd cmd) {
  int updated = 0;
  for (Map.Entry<String, List<IdxRecord>> entry : cmd.getUpsertIdxRecords().entrySet()) {
    updated += upsertRecords(entry.getKey(), entry.getValue());
  }
  for (Map.Entry<String, List<IdxRecord>> entry : cmd.getDeleteIdxRecords().entrySet()) {
    deleteRecords(entry.getKey(), entry.getValue());
  }
  return updated;
}
```

Add helpers:

```java
private int upsertRecords(String idxName, List<IdxRecord> records) {
  if (CollectionUtils.isEmpty(records)) {
    return 0;
  }
  String collectionName = collectionName(idxName);
  ensureCollection(collectionName, records);
  List<QdrantUpsertRequest.PointStruct> points = new ArrayList<>();
  for (IdxRecord record : records) {
    QdrantPoint point = QdrantRecordConvertor.toPoint(record, config.getNamespace());
    points.add(new QdrantUpsertRequest.PointStruct(point.getId(), point.getVectors(), point.getPayload()));
  }
  ForestResponse<String> response = pointClient.upsert(collectionName, new QdrantUpsertRequest(points));
  ensureSuccess(response, "upsert qdrant points");
  return records.size();
}

private void deleteRecords(String idxName, List<IdxRecord> records) {
  if (CollectionUtils.isEmpty(records)) {
    return;
  }
  List<String> pointIds =
      records.stream()
          .map(record -> QdrantPointIdUtils.toPointId(record.getIdxName(), record.getDocId()))
          .collect(Collectors.toList());
  ForestResponse<String> response = pointClient.delete(collectionName(idxName), pointIds);
  ensureSuccess(response, "delete qdrant points");
}

private String collectionName(String idxName) {
  return QdrantCollectionNameUtils.toCollectionName(
      config.getCollectionPrefix(), config.getNamespace(), idxName);
}

private void ensureSuccess(ForestResponse<String> response, String action) {
  if (!response.isSuccess()) {
    throw new RuntimeException(action + " failed: " + response.getContent());
  }
}
```

Use a simple `ensureCollection` first:

```java
private void ensureCollection(String collectionName, List<IdxRecord> records) {
  ForestResponse<String> existed = collectionClient.getCollection(collectionName);
  if (existed.isSuccess()) {
    return;
  }
  Integer dimension = firstVectorDimension(records);
  if (dimension == null) {
    dimension = config.getVectorDimension();
  }
  if (dimension == null) {
    throw new IllegalArgumentException("qdrant collection requires vectorDimension or at least one vector field");
  }
  Map<String, QdrantCreateCollectionRequest.VectorConfig> vectors = new HashMap<>();
  for (IdxRecord record : records) {
    QdrantPoint point = QdrantRecordConvertor.toPoint(record, config.getNamespace());
    for (Map.Entry<String, float[]> entry : point.getVectors().entrySet()) {
      vectors.put(entry.getKey(), new QdrantCreateCollectionRequest.VectorConfig(entry.getValue().length, config.getDistance()));
    }
  }
  if (vectors.isEmpty()) {
    vectors.put("default", new QdrantCreateCollectionRequest.VectorConfig(dimension, config.getDistance()));
  }
  ForestResponse<String> created =
      collectionClient.createCollection(collectionName, new QdrantCreateCollectionRequest(vectors));
  ensureSuccess(created, "create qdrant collection");
}

private Integer firstVectorDimension(List<IdxRecord> records) {
  for (IdxRecord record : records) {
    QdrantPoint point = QdrantRecordConvertor.toPoint(record, config.getNamespace());
    for (float[] vector : point.getVectors().values()) {
      return vector.length;
    }
  }
  return null;
}
```

- [ ] **Step 3: Add imports and compile**

Add the imports required by the snippets above, then run:

```bash
mvn -pl cloudext/impl/search-engine/qdrant -am test -DskipTests
```

Expected: PASS.

- [ ] **Step 4: Commit**

```bash
git add cloudext/impl/search-engine/qdrant/src/main/java
git commit -m "feat: implement qdrant record writes"
```

---

### Task 7: Implement Qdrant Search and mGet

**Files:**
- Modify: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/QdrantSearchClient.java`
- Create: `cloudext/impl/search-engine/qdrant/src/main/java/com/antgroup/openspg/cloudext/impl/searchengine/qdrant/util/QdrantResponseConvertor.java`

- [ ] **Step 1: Add response conversion utility**

Create `QdrantResponseConvertor.java`:

```java
package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.antgroup.openspg.cloudext.impl.searchengine.qdrant.QdrantConstants;
import com.antgroup.openspg.cloudext.interfaces.searchengine.model.idx.record.IdxRecord;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class QdrantResponseConvertor {

  private QdrantResponseConvertor() {}

  public static List<IdxRecord> toIdxRecords(String content) {
    JSONObject root = JSONObject.parseObject(content);
    Object result = root.get("result");
    JSONArray array;
    if (result instanceof JSONArray) {
      array = (JSONArray) result;
    } else {
      array = ((JSONObject) result).getJSONArray("points");
    }
    List<IdxRecord> records = new ArrayList<>();
    if (array == null) {
      return records;
    }
    for (int i = 0; i < array.size(); i++) {
      JSONObject item = array.getJSONObject(i);
      JSONObject payload = item.getJSONObject("payload");
      if (payload == null) {
        payload = new JSONObject();
      }
      Map<String, Object> fields = new HashMap<>(payload);
      String idxName = payload.getString(QdrantConstants.IDX_NAME);
      String label = payload.getString(QdrantConstants.LABEL);
      String docId = payload.getString(QdrantConstants.ID);
      double score = item.containsKey(QdrantConstants.SCORE) ? item.getDoubleValue(QdrantConstants.SCORE) : 1.0D;
      IdxRecord record = new IdxRecord(idxName, label, docId, score, fields);
      records.add(record);
    }
    return records;
  }
}
```

- [ ] **Step 2: Implement mGet**

In `QdrantSearchClient`, replace `mGet`:

```java
@Override
public List<IdxRecord> mGet(IdxGetQuery query) {
  List<String> pointIds =
      query.getDocIds().stream()
          .map(docId -> QdrantPointIdUtils.toPointId(query.getIdxName(), docId))
          .collect(Collectors.toList());
  ForestResponse<String> response = pointClient.get(collectionName(query.getIdxName()), pointIds, true);
  ensureSuccess(response, "get qdrant points");
  return QdrantResponseConvertor.toIdxRecords(response.getContent());
}
```

- [ ] **Step 3: Implement search dispatch**

In `QdrantSearchClient`, replace `search`:

```java
@Override
public List<IdxRecord> search(SearchRequest request) {
  if (request.getQuery() instanceof VectorSearchQuery) {
    return vectorSearch(request, (VectorSearchQuery) request.getQuery());
  }
  if (request.getQuery() instanceof FullTextSearchQuery) {
    return scrollSearch(request, fullTextFilter((FullTextSearchQuery) request.getQuery()));
  }
  if (request.getQuery() instanceof CustomSearchQuery) {
    return customSearch(request, (CustomSearchQuery) request.getQuery());
  }
  return scrollSearch(request, QdrantQueryConvertor.toFilter(request.getQuery()));
}
```

Add vector search:

```java
private List<IdxRecord> vectorSearch(SearchRequest request, VectorSearchQuery query) {
  Map<String, Object> vector = new HashMap<>();
  vector.put("name", QdrantVectorUtils.toVectorName(query.getPropertyKey()));
  vector.put("vector", query.getQueryVector());
  QdrantFilter filter = labelFilter(query.getLabel());
  QdrantSearchRequest qdrantRequest =
      new QdrantSearchRequest(vector, filter, request.getSize() == null ? 10 : request.getSize(), true);
  ForestResponse<String> response =
      pointClient.search(collectionName(request.getIndexName()), qdrantRequest);
  ensureSuccess(response, "search qdrant points");
  return QdrantResponseConvertor.toIdxRecords(response.getContent());
}
```

Add scroll search:

```java
private List<IdxRecord> scrollSearch(SearchRequest request, QdrantFilter filter) {
  Map<String, Object> body = new HashMap<>();
  body.put("filter", filter);
  body.put("limit", request.getSize() == null ? 10 : request.getSize());
  body.put("with_payload", true);
  ForestResponse<String> response = pointClient.scroll(collectionName(request.getIndexName()), body);
  ensureSuccess(response, "scroll qdrant points");
  return QdrantResponseConvertor.toIdxRecords(response.getContent());
}
```

Add full text and label helpers:

```java
private QdrantFilter fullTextFilter(FullTextSearchQuery query) {
  List<QdrantFieldCondition> conditions = new ArrayList<>();
  String propertyKey = query.getPropertyKey() == null ? "name" : query.getPropertyKey();
  conditions.add(new QdrantFieldCondition(propertyKey, QdrantMatch.text(query.getQueryString())));
  if (query.getLabelConstraints() != null) {
    for (String label : query.getLabelConstraints()) {
      conditions.add(new QdrantFieldCondition(QdrantConstants.LABEL, QdrantMatch.value(label)));
    }
  }
  return new QdrantFilter(conditions, Collections.emptyList(), Collections.emptyList());
}

private QdrantFilter labelFilter(String label) {
  if (StringUtils.isBlank(label)) {
    return new QdrantFilter(Collections.emptyList(), Collections.emptyList(), Collections.emptyList());
  }
  return new QdrantFilter(
      Collections.singletonList(new QdrantFieldCondition(QdrantConstants.LABEL, QdrantMatch.value(label))),
      Collections.emptyList(),
      Collections.emptyList());
}
```

Add custom search:

```java
private List<IdxRecord> customSearch(SearchRequest request, CustomSearchQuery query) {
  JSONObject body = JSONObject.parseObject(query.getCustomQuery());
  if (!body.containsKey("with_payload")) {
    body.put("with_payload", true);
  }
  if (!body.containsKey("limit")) {
    body.put("limit", request.getSize() == null ? 10 : request.getSize());
  }
  ForestResponse<String> response = pointClient.scroll(collectionName(request.getIndexName()), body);
  ensureSuccess(response, "custom qdrant search");
  return QdrantResponseConvertor.toIdxRecords(response.getContent());
}
```

- [ ] **Step 4: Compile**

Run:

```bash
mvn -pl cloudext/impl/search-engine/qdrant -am test -DskipTests
```

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add cloudext/impl/search-engine/qdrant/src/main/java
git commit -m "feat: implement qdrant search reads"
```

---

### Task 8: Wire Qdrant Into Runtime Classpaths

**Files:**
- Modify: `server/core/schema/service/pom.xml`
- Modify: `builder/core/pom.xml`
- Check and modify only if needed: `server/arks/sofaboot/pom.xml`

- [ ] **Step 1: Add Qdrant implementation dependency to schema service**

In `server/core/schema/service/pom.xml`, add next to other search-engine implementations:

```xml
<dependency>
  <groupId>com.antgroup.openspg.cloudext</groupId>
  <artifactId>cloudext-impl-search-engine-qdrant</artifactId>
</dependency>
```

- [ ] **Step 2: Add Qdrant implementation dependency to builder core**

In `builder/core/pom.xml`, add next to other search-engine implementations:

```xml
<dependency>
  <groupId>com.antgroup.openspg.cloudext</groupId>
  <artifactId>cloudext-impl-search-engine-qdrant</artifactId>
</dependency>
```

- [ ] **Step 3: Compile affected modules**

Run:

```bash
mvn -pl server/core/schema/service,builder/core -am test -DskipTests
```

Expected: PASS.

- [ ] **Step 4: Commit**

```bash
git add server/core/schema/service/pom.xml builder/core/pom.xml
git commit -m "feat: wire qdrant search engine dependency"
```

---

### Task 9: Route Schema Sync Through Generic Graph and Search Syncers

**Files:**
- Modify: `server/core/schema/service/src/main/resources/spring/spring-schema.xml`
- Modify: `server/core/schema/service/src/main/java/com/antgroup/openspg/server/core/schema/service/alter/sync/GraphStorageSyncer.java`
- Modify: `server/core/schema/service/src/main/java/com/antgroup/openspg/server/core/schema/service/alter/sync/SearchEngineSyncer.java`

- [ ] **Step 1: Update syncer implementations**

In `GraphStorageSyncer.java`, replace `AppEnvConfig` injection with `ProjectService`:

```java
@Autowired private ProjectService projectService;
```

Replace the client construction with:

```java
GraphStoreClient graphStoreClient =
    GraphStoreClientDriverManager.getClient(projectService.getGraphStoreUrl(projectId));
graphStoreClient.alterSchema(schemaEditCmd);
```

In `SearchEngineSyncer.java`, inject `ProjectManager` if accessible from module dependencies, otherwise inject `DefaultValue` plus a small helper. Preferred if dependency allows:

```java
@Autowired private ProjectManager projectManager;
```

Replace the client construction with:

```java
SearchEngineClient searchEngineClient =
    SearchEngineClientDriverManager.getClient(projectManager.getSearchEngineUrl(projectId));
searchEngineClient.alterSchema(schemaEditCmd);
```

If `ProjectManager` is not available from `core-schema-service`, instead inject `ProjectService` and `DefaultValue`, then use `GraphStoreUrlUtils.buildProjectSearchEngineUrl(defaultValue.getSearchEngineUrl(), project.getNamespace())`.

- [ ] **Step 2: Update Spring schema syncer map**

In `spring-schema.xml`, replace:

```xml
<!--<entry key="GRAPH" value-ref="graphStorageSyncer"/>
<entry key="SEARCH_ENGINE" value-ref="searchEngineSyncer"/>-->
<entry key="GRAPH" value-ref="neo4jSyncer"/>
```

with:

```xml
<entry key="GRAPH" value-ref="graphStorageSyncer"/>
<entry key="SEARCH_ENGINE" value-ref="searchEngineSyncer"/>
```

Keep the `neo4jSyncer` bean for backward compatibility.

- [ ] **Step 3: Compile**

Run:

```bash
mvn -pl server/core/schema/service -am test -DskipTests
```

Expected: PASS.

- [ ] **Step 4: Commit**

```bash
git add server/core/schema/service/src/main/resources/spring/spring-schema.xml server/core/schema/service/src/main/java/com/antgroup/openspg/server/core/schema/service/alter/sync/GraphStorageSyncer.java server/core/schema/service/src/main/java/com/antgroup/openspg/server/core/schema/service/alter/sync/SearchEngineSyncer.java
git commit -m "feat: use generic schema syncers"
```

---

### Task 10: Fix Project Search URL Derivation

**Files:**
- Modify: `server/common/service/src/main/java/com/antgroup/openspg/server/common/service/project/GraphStoreUrlUtils.java`
- Modify: `server/common/service/src/test/java/com/antgroup/openspg/server/common/service/project/GraphStoreUrlUtilsTest.java`
- Modify: `server/biz/common/src/main/java/com/antgroup/openspg/server/biz/common/impl/ProjectManagerImpl.java`

- [ ] **Step 1: Add failing Qdrant URL test**

In `GraphStoreUrlUtilsTest.java`, add:

```java
@Test
public void buildQdrantSearchEngineUrlWithNamespace() {
  String actual =
      GraphStoreUrlUtils.buildProjectSearchEngineUrl(
          "qdrant://qdrant-host:6333?scheme=http&collectionPrefix=openspg", "SmartIMS");

  UriComponents uri = UriComponentsBuilder.fromUriString(actual).build();
  Assertions.assertEquals("qdrant", uri.getScheme());
  Assertions.assertEquals("qdrant-host", uri.getHost());
  Assertions.assertEquals("6333", String.valueOf(uri.getPort()));
  Assertions.assertEquals("SmartIMS", uri.getQueryParams().getFirst("namespace"));
  Assertions.assertEquals("openspg", uri.getQueryParams().getFirst("collectionPrefix"));
}
```

- [ ] **Step 2: Run test**

Run:

```bash
mvn -pl server/common/service -Dtest=GraphStoreUrlUtilsTest test
```

Expected: PASS may already happen for namespace; if it passes, keep the test as regression coverage.

- [ ] **Step 3: Remove Neo4j search URL shortcut**

In `ProjectManagerImpl.getSearchEngineUrl`, replace the method body:

```java
Project project = projectService.queryById(projectId);
if (project == null) {
  return defaultValue.getSearchEngineUrl();
}
return GraphStoreUrlUtils.buildProjectSearchEngineUrl(
    defaultValue.getSearchEngineUrl(), project.getNamespace());
```

Remove now-unused local `graphStoreUrl` and `graphStoreUri` variables.

- [ ] **Step 4: Compile tests**

Run:

```bash
mvn -pl server/biz/common,server/common/service -am test -DskipTests
```

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add server/common/service/src/main/java/com/antgroup/openspg/server/common/service/project/GraphStoreUrlUtils.java server/common/service/src/test/java/com/antgroup/openspg/server/common/service/project/GraphStoreUrlUtilsTest.java server/biz/common/src/main/java/com/antgroup/openspg/server/biz/common/impl/ProjectManagerImpl.java
git commit -m "feat: derive search urls from search backend"
```

---

### Task 11: Handle TuGraph Writer Edge Upsert Behavior

**Files:**
- Modify: `builder/runner/local/src/main/java/com/antgroup/openspg/builder/runner/local/physical/sink/impl/Neo4jSinkWriter.java`

- [ ] **Step 1: Inspect current edge write path**

Run:

```bash
rg -n "upsertEdge\\(" builder/runner/local/src/main/java/com/antgroup/openspg/builder/runner/local/physical/sink/impl/Neo4jSinkWriter.java cloudext/impl/graph-store/tugraph/src/main/java/com/antgroup/openspg/cloudext/impl/graphstore/tugraph/TuGraphStoreClient.java
```

Expected: show that `Neo4jSinkWriter` calls `client.upsertEdge(edge.getLabel(), edgeRecords)` and TuGraph's two-argument edge upsert delegates to a supported path.

- [ ] **Step 2: Make edge writer explicitly avoid adjacent vertex upsert**

In `Neo4jSinkWriter.writeEdge`, replace:

```java
client.upsertEdge(edge.getLabel(), edgeRecords);
```

with:

```java
client.upsertEdge(edge.getLabel(), edgeRecords, false);
```

This matches the writer's existing behavior of writing nodes before edges and avoids TuGraph's unsupported adjacent vertex upsert branch.

- [ ] **Step 3: Compile builder runner**

Run:

```bash
mvn -pl builder/runner/local -am test -DskipTests
```

Expected: PASS.

- [ ] **Step 4: Commit**

```bash
git add builder/runner/local/src/main/java/com/antgroup/openspg/builder/runner/local/physical/sink/impl/Neo4jSinkWriter.java
git commit -m "fix: avoid adjacent vertex upsert for graph writer"
```

---

### Task 12: Switch Defaults and Compose Services

**Files:**
- Modify: `server/arks/sofaboot/src/main/resources/config/application-default.properties`
- Modify: `dev/release/docker-compose.yml`
- Modify: `dev/release/docker-compose-west.yml`
- Modify: `dev/test/docker-compose.yml`

- [ ] **Step 1: Update application defaults**

In `application-default.properties`, replace:

```properties
cloudext.graphstore.url=neo4j://release-openspg-neo4j:7687?user=neo4j&password=neo4j@openspg&database=neo4j
cloudext.searchengine.url=neo4j://release-openspg-neo4j:7687?user=neo4j&password=neo4j@openspg&database=neo4j
```

with:

```properties
cloudext.graphstore.url=tugraph://release-openspg-tugraph:7070?accessId=admin&accessKey=73@TuGraph&graphName=default&timeout=30
cloudext.searchengine.url=qdrant://release-openspg-qdrant:6333?scheme=http&collectionPrefix=openspg
```

- [ ] **Step 2: Add Qdrant service to compose files**

Add this service to `dev/release/docker-compose.yml`, `dev/release/docker-compose-west.yml`, and `dev/test/docker-compose.yml`:

```yaml
  qdrant:
    restart: always
    image: qdrant/qdrant:latest
    container_name: release-openspg-qdrant
    ports:
      - "6333:6333"
    volumes:
      - /etc/localtime:/etc/localtime:ro
```

Update server `depends_on` to include `qdrant`.

- [ ] **Step 3: Add TuGraph service only if no release TuGraph service already exists**

Search:

```bash
rg -n "tugraph|7070|TuGraph" dev
```

If no TuGraph service exists, add a TuGraph service using the project's approved image. Do not invent a private image name. If there is no approved TuGraph image in the repo, leave the graphstore URL configurable and document that TuGraph service provisioning is external for this phase.

- [ ] **Step 4: Compile package without running containers**

Run:

```bash
mvn -pl server/arks/sofaboot -am test -DskipTests
```

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add server/arks/sofaboot/src/main/resources/config/application-default.properties dev/release/docker-compose.yml dev/release/docker-compose-west.yml dev/test/docker-compose.yml
git commit -m "chore: switch defaults to tugraph and qdrant"
```

---

### Task 13: Verification Pass

**Files:**
- No source edits unless verification finds a bug.

- [ ] **Step 1: Run focused Qdrant tests**

Run:

```bash
mvn -pl cloudext/impl/search-engine/qdrant test
```

Expected: PASS.

- [ ] **Step 2: Run common-service URL tests**

Run:

```bash
mvn -pl server/common/service -Dtest=GraphStoreUrlUtilsTest test
```

Expected: PASS.

- [ ] **Step 3: Run affected module compile**

Run:

```bash
mvn -pl cloudext/impl/search-engine/qdrant,server/core/schema/service,builder/core,builder/runner/local,server/biz/common -am test -DskipTests
```

Expected: PASS.

- [ ] **Step 4: Inspect Neo4j references that remain**

Run:

```bash
rg -n "neo4j|Neo4jSyncer|cloudext.searchengine.url=neo4j|cloudext.graphstore.url=neo4j" server cloudext builder dev docs -g '!**/target/**' -g '!**/static/**'
```

Expected: Remaining Neo4j references are backward-compatible modules, tests, docs, or guarded legacy paths. No default runtime path should point search to Neo4j.

- [ ] **Step 5: Commit verification fixes if any**

If verification required fixes:

```bash
git status --short
git add path/to/verified-fix.java path/to/verified-test.java
git commit -m "fix: complete tugraph qdrant backend verification"
```

If no fixes were needed, do not create an empty commit.

---

## Plan Self-Review

- Spec coverage: The plan covers Qdrant module creation, pluggable driver registration, data mapping, schema/write/search behavior, schema sync routing, project URL changes, TuGraph writer behavior, defaults, and verification.
- Scope check: This remains one backend replacement project with two coordinated backend layers; no independent UI or API redesign is included.
- Placeholder scan: The only conditional step is TuGraph compose image provisioning because the repo must provide or approve the image name before it can be written safely.
- Type consistency: The plan consistently uses `SearchEngineClient`, `IdxRecord`, `IdxSchemaAlterCmd`, `SearchRequest`, `QdrantConfig`, and Forest clients under the Qdrant module.
