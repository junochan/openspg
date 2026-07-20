# OpenSPG 知识构建与检索流程说明

本文面向第一次接触 OpenSPG 的研发同学，目标是把“数据如何进图、图如何被查、后续怎么接入和改造”讲清楚。

OpenSPG 不是单一的 RAG 库，而是一个知识图谱引擎。它把领域知识图谱拆成五类能力：

- `SPG-Schema`：定义领域类型、属性、关系、事件、概念、索引与语义规则。
- `SPG-Builder`：把结构化或非结构化数据转成符合 Schema 的图谱记录。
- `Graph/Search Storage`：把 SPG Schema 和 SPG Record 同步到图存储和搜索引擎。
- `SPG-Reasoner`：执行 KGDSL/GQL 查询和规则推理。
- `Cloudext`：适配 Neo4j、TuGraph、Elasticsearch、对象存储等外部系统。

相关入口：

- 项目说明：[README_cn.md](/home/junochan/workspace/openspg/README_cn.md:17)
- Builder 节点类型：[NodeTypeEnum.java](/home/junochan/workspace/openspg/builder/model/src/main/java/com/antgroup/openspg/builder/model/pipeline/enums/NodeTypeEnum.java:16)
- 图存储接口：[GraphStoreClient.java](/home/junochan/workspace/openspg/cloudext/interface/graph-store/src/main/java/com/antgroup/openspg/cloudext/interfaces/graphstore/GraphStoreClient.java:22)
- 搜索接口：[SearchEngineClient.java](/home/junochan/workspace/openspg/cloudext/interface/search-engine/src/main/java/com/antgroup/openspg/cloudext/interfaces/searchengine/SearchEngineClient.java:22)
- Reasoner 语法：[KGDSL.g4](/home/junochan/workspace/openspg/reasoner/kgdsl-parser/src/main/antlr4/com/antgroup/openspg/reasoner/KGDSL.g4:13)

## 1. 总体架构

OpenSPG 的主流程可以理解为三条链：

```mermaid
flowchart LR
    A[建模: SPG-Schema] --> B[构建: SPG-Builder / KAG Builder]
    B --> C[写入: SPGRecord / SubGraphRecord]
    C --> D[GraphStore: Neo4j/TuGraph 等]
    C --> E[SearchEngine: ES/Neo4j Search 等]
    D --> F[图查询 / PageRank / Reasoner]
    E --> G[文本检索 / 向量检索 / 自定义检索]
    F --> H[上层应用: KAG / 业务服务 / API]
    G --> H
```

更具体地说：

- Schema 先进入 OpenSPG 元数据，再同步到图存储和搜索引擎。
- 构建任务读取数据，生成 `BuilderRecord`、`SPGRecord` 或 `SubGraphRecord`。
- 图谱记录写入图存储；带文本/向量索引的记录同步到搜索引擎。
- 检索阶段可以走 Search API、Graph API、Query API 或 Reasoner API。

## 2. 核心概念

### 2.1 Project 与 Namespace

每个项目有自己的 `projectId` 和 namespace。Schema 类型通常带 namespace，例如 `Risk.Person`、`MyKB.Chunk`。构建、写入、检索时如果 label 或 type 没带对 namespace，最常见的结果就是写入成功但查询不到，或者 Reasoner 匹配不到类型。

### 2.2 SPG-Schema

Schema 是 OpenSPG 的中心。它不是简单的 label 声明，而是包括：

- `EntityType`：实体类型。
- `EventType`：事件类型。
- `ConceptType`：概念类型。
- `IndexType`：索引类类型，例如 Chunk、AtomicQuery、KnowledgeUnit。
- `StandardType`：标准类型。
- `Property`：属性。
- `Relation`：关系。
- `LogicalRule` / `TripleSemantic`：语义与规则。

核心模型在：

- [ProjectSchema.java](/home/junochan/workspace/openspg/server/core/schema/model/src/main/java/com/antgroup/openspg/core/schema/model/type/ProjectSchema.java:27)
- [BaseSPGType.java](/home/junochan/workspace/openspg/server/core/schema/model/src/main/java/com/antgroup/openspg/core/schema/model/type/BaseSPGType.java:63)
- [Property.java](/home/junochan/workspace/openspg/server/core/schema/model/src/main/java/com/antgroup/openspg/core/schema/model/predicate/Property.java:43)
- [Relation.java](/home/junochan/workspace/openspg/server/core/schema/model/src/main/java/com/antgroup/openspg/core/schema/model/predicate/Relation.java:38)

### 2.3 构建记录

构建阶段常见记录模型：

- `BuilderRecord`：结构化原始记录，包含 `recordId`、`SPGTypeIdentifier` 和属性 map。
- `EntityRecord` / `EventRecord` / `ConceptRecord`：符合 SPG 类型的节点记录。
- `RelationRecord`：关系记录。
- `SPGRecordManipulateCmd`：提交给图存储的增删改命令。
- `SubGraphRecord`：非结构化抽取结果，包含节点列表和边列表。
- `ChunkRecord`：文本块记录。

关键文件：

- [BuilderRecord.java](/home/junochan/workspace/openspg/builder/model/src/main/java/com/antgroup/openspg/builder/model/record/BuilderRecord.java:28)
- [BaseSPGRecord.java](/home/junochan/workspace/openspg/builder/model/src/main/java/com/antgroup/openspg/builder/model/record/BaseSPGRecord.java:25)
- [RelationRecord.java](/home/junochan/workspace/openspg/builder/model/src/main/java/com/antgroup/openspg/builder/model/record/RelationRecord.java:25)
- [SubGraphRecord.java](/home/junochan/workspace/openspg/builder/model/src/main/java/com/antgroup/openspg/builder/model/record/SubGraphRecord.java:31)

## 3. Schema 发布流程

无论接入结构化还是非结构化数据，都建议先明确 Schema。流程如下：

```mermaid
sequenceDiagram
    participant Client
    participant SchemaController
    participant SchemaManager
    participant SchemaAlterPipeline
    participant DB
    participant GraphStore
    participant SearchEngine

    Client->>SchemaController: POST /public/v1/schema/alterSchema
    SchemaController->>SchemaController: 补齐 property/relation 引用
    SchemaController->>SchemaManager: alterSchema(request)
    SchemaManager->>SchemaManager: 获取项目并加发布锁
    SchemaManager->>SchemaAlterPipeline: run(context)
    SchemaAlterPipeline->>DB: 持久化元数据
    SchemaAlterPipeline->>GraphStore: 同步图 Schema
    SchemaAlterPipeline->>SearchEngine: 同步索引 Schema
```

源码链路：

- API 入口：[SchemaController.java](/home/junochan/workspace/openspg/server/api/http-server/src/main/java/com/antgroup/openspg/server/api/http/server/openapi/SchemaController.java:129)
- 业务加锁与上下文构造：[SchemaManagerImpl.java](/home/junochan/workspace/openspg/server/biz/schema/src/main/java/com/antgroup/openspg/server/biz/schema/impl/SchemaManagerImpl.java:59)
- 发布流水线：[SchemaAlterPipeline.java](/home/junochan/workspace/openspg/server/core/schema/service/src/main/java/com/antgroup/openspg/server/core/schema/service/alter/SchemaAlterPipeline.java:38)
- 后处理同步图和搜索：[PostProcessStage.java](/home/junochan/workspace/openspg/server/core/schema/service/src/main/java/com/antgroup/openspg/server/core/schema/service/alter/stage/PostProcessStage.java:46)

### 接入建议

新业务接入时先做这几件事：

1. 创建项目，确认 `projectId`、namespace、graphStoreUrl。
2. 定义实体、事件、概念、Chunk/Index 类型。
3. 给需要检索的属性设置文本、向量或稀疏向量索引。
4. 调 `/public/v1/schema/alterSchema` 发布 Schema。
5. 调 `/public/v1/schema/queryProjectSchema` 检查最终生效 Schema。

### 修改 Schema 相关逻辑

常见修改点：

- 改类型模型：`server/core/schema/model/...`
- 改 Schema 发布流程：`SchemaAlterPipeline` 或其 stage。
- 改同步到图存储：`server/core/schema/service/.../sync/GraphStorageSyncer`
- 改同步到搜索引擎：`server/core/schema/service/.../sync/SearchEngineSyncer`
- 改 SPG 到后端 Schema 转换：`cloudext/interface/graph-store` 和 `cloudext/interface/search-engine`

## 4. 结构化知识构建

结构化知识指 CSV、数据库表、ODPS 表、JSON 行等已经有明确字段的数据。典型目标是把字段映射成实体属性、关系边或事件。

OpenSPG 里有两条结构化构建路径：

- Java Builder 核心流水线：适合 SDK、测试、内部扩展。
- KAG Structure Builder 调度流水线：适合产品化任务和服务端提交。

### 4.1 Java Builder 核心流水线

Java Builder 的主模型是 `Pipeline`。它会被翻译成逻辑计划，再翻译成物理计划，最后批量执行。

```mermaid
flowchart LR
    A[CSV/String Source] --> B[BuilderRecord]
    B --> C[SPGTypeMappingProcessor]
    C --> D[RelationMappingProcessor]
    D --> E[Vectorizer/BuilderIndex/Check 可选]
    E --> F[GraphStoreSinkWriter / Neo4jSinkWriter]
    F --> G[GraphStore]
```

执行链路：

1. `LocalBuilderRunner.init` 把 `Pipeline` 转成 `LogicalPlan`。
2. 识别 source 和 sink。
3. `PhysicalPlan` 根据节点类型构造物理 processor。
4. `DefaultBuilderExecutor` 初始化所有物理节点。
5. `LocalBuilderRunner.execute` 从 source 批量读取记录。
6. 中间 processor 逐步转换记录。
7. sink 把 `BaseSPGRecord` 写入图存储。

源码入口：

- Runner 初始化与执行：[LocalBuilderRunner.java](/home/junochan/workspace/openspg/builder/runner/local/src/main/java/com/antgroup/openspg/builder/runner/local/LocalBuilderRunner.java:66)
- 逻辑计划解析：[LogicalPlan.java](/home/junochan/workspace/openspg/builder/core/src/main/java/com/antgroup/openspg/builder/core/logical/LogicalPlan.java:45)
- 物理计划解析：[PhysicalPlan.java](/home/junochan/workspace/openspg/builder/core/src/main/java/com/antgroup/openspg/builder/core/physical/PhysicalPlan.java:49)
- 执行器：[DefaultBuilderExecutor.java](/home/junochan/workspace/openspg/builder/core/src/main/java/com/antgroup/openspg/builder/core/runtime/impl/DefaultBuilderExecutor.java:34)

### 4.2 结构化映射

结构化映射的核心是 `SPGTypeMappingProcessor` 和 `SPGTypeMappingHelper`。

它做的事情包括：

- 读取项目 Schema。
- 根据映射配置找到目标 SPG 类型。
- 把输入字段映射为属性。
- 对需要预测或补齐的属性调用 predicting 策略。
- 对主语做 linking/fusing。
- 生成实体、事件、概念或关系记录。

核心文件：

- [SPGTypeMappingProcessor.java](/home/junochan/workspace/openspg/builder/core/src/main/java/com/antgroup/openspg/builder/core/physical/process/SPGTypeMappingProcessor.java:1)
- [SPGTypeMappingHelper.java](/home/junochan/workspace/openspg/builder/core/src/main/java/com/antgroup/openspg/builder/core/physical/process/SPGTypeMappingHelper.java:63)
- linking 策略：[builder/model/.../linking](/home/junochan/workspace/openspg/builder/model/src/main/java/com/antgroup/openspg/builder/model/pipeline/config/linking/IdEqualsLinkingConfig.java:1)
- fusing 策略：[builder/model/.../fusing](/home/junochan/workspace/openspg/builder/model/src/main/java/com/antgroup/openspg/builder/model/pipeline/config/fusing/OverwriteFusingConfig.java:1)
- predicting 策略：[builder/model/.../predicting](/home/junochan/workspace/openspg/builder/model/src/main/java/com/antgroup/openspg/builder/model/pipeline/config/predicting/OperatorPredictingConfig.java:1)

### 4.3 结构化写入

结构化结果最终进入 sink。

`GraphStoreSinkWriter` 的流程：

1. 根据项目 `graphStoreUrl` 获取 `GraphStoreClient`。
2. 过滤并校验 `BaseSPGRecord`。
3. 包装成 `SPGRecordAlterItem`。
4. 调用 `graphStoreClient.manipulateRecord`。
5. 由 cloudext 把 SPG 记录转换成 LPG 点边，写入后端。

入口：

- [GraphStoreSinkWriter.java](/home/junochan/workspace/openspg/builder/runner/local/src/main/java/com/antgroup/openspg/builder/runner/local/physical/sink/impl/GraphStoreSinkWriter.java:42)
- [BaseLPGGraphStoreClient.java](/home/junochan/workspace/openspg/cloudext/interface/graph-store/src/main/java/com/antgroup/openspg/cloudext/interfaces/graphstore/BaseLPGGraphStoreClient.java:89)

### 4.4 KAG Structure Builder 调度路径

产品化结构化构建走调度 DAG。`KagStructureBuilderTranslate` 会把一个结构化 BuilderJob 翻译成任务图：

```mermaid
flowchart LR
    A[可选: CheckPartition] --> B[Scanner]
    B --> C[Mapping]
    C --> D{Entity Mapping?}
    D -- yes --> E[Vectorizer]
    E --> F[Writer]
    D -- no: Relation Mapping --> F
```

源码：

- [KagStructureBuilderTranslate.java](/home/junochan/workspace/openspg/server/core/scheduler/service/src/main/java/com/antgroup/openspg/server/core/scheduler/service/translate/builder/KagStructureBuilderTranslate.java:47)

这个路径适合业务方通过服务端提交批处理任务，由 Scheduler 负责调度、重试、任务状态、对象存储中间结果。

### 4.5 结构化接入方式

优先级从简单到完整：

1. 只想直接写点边：使用 `/public/v1/graph/upsertVertex` 和 `/public/v1/graph/upsertEdge`。
2. 已经能生成 `SubGraphRecord`：使用 `/public/v1/graph/writerGraph`。
3. 需要字段映射、批处理、任务状态：走结构化 BuilderJob / Scheduler。
4. 需要自定义 Java 流水线：扩展 Builder 的 source、processor、sink。

## 5. 非结构化知识构建

非结构化知识指 PDF、DOCX、TXT、Markdown、网页文本等。它通常需要切分、LLM 抽取、实体标准化、关系补全、向量化和对齐。

OpenSPG 服务端的非结构化构建主要通过 KAG Builder DAG 编排。这里的“KAG”不是另一个存储系统，而是 OpenSPG 服务端调用 Python/KAG 组件完成 Reader、Splitter、Extractor、Vectorizer、Alignment 等能力，最终仍写入 OpenSPG 图存储。

### 5.1 提交入口

服务端入口是：

- `POST /public/v1/builder/kag/submit`
- 控制器：[BuilderController.java](/home/junochan/workspace/openspg/server/api/http-server/src/main/java/com/antgroup/openspg/server/api/http/server/openapi/BuilderController.java:54)

提交后：

1. 创建 `BuilderJob`。
2. 设置 `type=KAG_COMMAND` 或对应 builder 类型。
3. 创建 `SchedulerJob`。
4. Scheduler 根据 translate type 生成任务 DAG。
5. 任务 DAG 逐步执行。

### 5.2 非结构化 DAG

`KagBuilderTranslate` 生成的任务图：

```mermaid
flowchart LR
    A[Create Index / Retrieval Sync] --> B{ODPS?}
    B -- yes --> C[CheckPartition]
    B -- no --> D[Reader]
    C --> D[Reader]
    D --> E[Splitter]
    E --> F1[Extractor: default or retrieval 1]
    E --> F2[Extractor: retrieval N]
    F1 --> G[Vectorizer]
    F2 --> G
    G --> H[Alignment]
    H --> I[Writer]
    I --> J[GraphStore]
```

源码：

- DAG 生成：[KagBuilderTranslate.java](/home/junochan/workspace/openspg/server/core/scheduler/service/src/main/java/com/antgroup/openspg/server/core/scheduler/service/translate/builder/KagBuilderTranslate.java:53)
- Reader 任务：`kagReaderSyncTask`
- Splitter 任务：`kagSplitterAsyncTask`
- Extractor 任务：`kagExtractorAsyncTask`
- Vectorizer 任务：`kagVectorizerAsyncTask`
- Alignment 任务：`kagAlignmentAsyncTask`
- Writer 任务：`kagWriterAsyncTask`

### 5.3 Reader

Reader 负责把原始文件或数据源读成文本内容。不同格式的解析通常由 Python/KAG 侧组件完成，Java 调度层负责传递配置、管理任务和中间结果。

输出通常进入对象存储，供 Splitter 读取。

### 5.4 Splitter

Splitter 负责把长文档切成 Chunk。Chunk 是非结构化知识图谱的关键桥梁：

- 图谱节点、边提供结构化事实。
- Chunk 保存原文上下文。
- 后续问答可以从图回到原文证据。

切分结果会保存成 `ChunkRecord` 或等价 JSON 中间文件。

### 5.5 Extractor

Extractor 负责从 Chunk 中抽取图谱。Java 侧通过 Pemja 调用 Python 组件：

- 调用方法常量：`BRIDGE_COMPONENT`
- 调用组件名：`EXTRACTOR_ABC`
- 输入：Chunk map、抽取配置、项目 Schema 上下文。
- 输出：`List<SubGraphRecord>`

源码：

- [KagExtractorAsyncTask.java](/home/junochan/workspace/openspg/server/core/scheduler/service/src/main/java/com/antgroup/openspg/server/core/scheduler/service/task/async/builder/KagExtractorAsyncTask.java:333)

Extractor 正常返回实体、事件、关系、Chunk 节点等子图。如果抽取失败，代码会降级创建一个 Chunk 节点，避免整个文档完全丢失。

典型抽取内容：

- 实体节点：人、机构、产品、疾病、合同等。
- 事件节点：交易、风险事件、诊疗事件等。
- 关系边：任职、持股、属于、发生于、因果等。
- Chunk 节点：原文片段。
- `source` 边：实体/事件/关系关联到 Chunk。

### 5.6 Vectorizer

Vectorizer 根据 Schema 中的索引配置，为节点属性生成向量。常见场景：

- `name` 向量：实体链接和相似召回。
- `content` 向量：Chunk 检索。
- 业务字段向量：如摘要、问题、知识点描述。

Java 任务调用 Python `VECTORIZER_ABC`，输出带向量属性的 `SubGraphRecord`。源码入口：

- [KagVectorizerAsyncTask.java](/home/junochan/workspace/openspg/server/core/scheduler/service/src/main/java/com/antgroup/openspg/server/core/scheduler/service/task/async/builder/KagVectorizerAsyncTask.java:263)

### 5.7 Alignment

Alignment 负责后处理和对齐，例如：

- 去掉非法 label。
- 实体链接。
- 相似实体补边。
- 标准化类型或名称。
- 与已有图谱融合。

Java 任务调用 Python `POSTPROCESSOR_ABC`。源码入口：

- [KagAlignmentAsyncTask.java](/home/junochan/workspace/openspg/server/core/scheduler/service/src/main/java/com/antgroup/openspg/server/core/scheduler/service/task/async/builder/KagAlignmentAsyncTask.java:256)

### 5.8 Writer

Writer 读取上游对象存储里的 `SubGraphRecord`，写入图存储。

流程：

1. 读取每个中间结果文件。
2. 反序列化为 `SubGraphRecord`。
3. 调用 `Neo4jSinkWriter.writeToNeo4j`。
4. 写完后移除向量字段，保留简化结果用于任务输出。

源码：

- [KagWriterAsyncTask.java](/home/junochan/workspace/openspg/server/core/scheduler/service/src/main/java/com/antgroup/openspg/server/core/scheduler/service/task/async/builder/KagWriterAsyncTask.java:294)
- [KagWriterAsyncTask.java](/home/junochan/workspace/openspg/server/core/scheduler/service/src/main/java/com/antgroup/openspg/server/core/scheduler/service/task/async/builder/KagWriterAsyncTask.java:320)

### 5.9 直接写入 SubGraph

如果你的系统已经自己完成了抽取，可以绕过 Reader/Splitter/Extractor，直接调用：

- `POST /public/v1/graph/writerGraph`

这个接口会：

1. 加载项目 Schema。
2. 初始化 `Neo4jSinkWriter`。
3. 将请求里的 subGraph 转成 `SubGraphRecord`。
4. 写入图存储。
5. 如果开启 `enableLeadTo`，会额外调用 `ReasonProcessor` 做事件推理，再把推理结果写回图存储。

源码：

- [GraphController.java](/home/junochan/workspace/openspg/server/api/http-server/src/main/java/com/antgroup/openspg/server/api/http/server/openapi/GraphController.java:165)

### 5.10 非结构化接入方式

常见选择：

1. 最完整：通过 `/public/v1/builder/kag/submit` 提交构建任务。
2. 已有文本解析和切分：实现或替换 Extractor/Vectorizer/Alignment。
3. 已有抽图结果：组装 `SubGraphRecord`，调用 `/public/v1/graph/writerGraph`。
4. 只想做原文检索：定义 `Chunk` IndexType，写 Chunk 节点和向量字段即可。

## 6. 图存储和搜索同步

### 6.1 SPG 到 LPG

OpenSPG 内部用 SPG 表达知识，后端图数据库通常是 LPG。`BaseLPGGraphStoreClient` 做两类转换：

- Schema：`SPGSchemaAlterCmd` 转成后端点边类型、属性、约束。
- Record：`SPGRecordManipulateCmd` 转成 `VertexRecord` 和 `EdgeRecord`。

写入顺序通常是：

1. 删除边。
2. 删除点。
3. 写点。
4. 写边。

入口：

- [BaseLPGGraphStoreClient.java](/home/junochan/workspace/openspg/cloudext/interface/graph-store/src/main/java/com/antgroup/openspg/cloudext/interfaces/graphstore/BaseLPGGraphStoreClient.java:89)
- [BaseLPGGraphStoreClient.java](/home/junochan/workspace/openspg/cloudext/interface/graph-store/src/main/java/com/antgroup/openspg/cloudext/interfaces/graphstore/BaseLPGGraphStoreClient.java:156)

### 6.2 搜索索引

搜索引擎侧支持：

- Schema 同步。
- 记录写入。
- ID/name 匹配。
- 全文检索。
- 向量检索。
- 自定义查询。

接口：

- [IdxDataQueryService.java](/home/junochan/workspace/openspg/cloudext/interface/search-engine/src/main/java/com/antgroup/openspg/cloudext/interfaces/searchengine/IdxDataQueryService.java:21)
- [SearchEngineClient.java](/home/junochan/workspace/openspg/cloudext/interface/search-engine/src/main/java/com/antgroup/openspg/cloudext/interfaces/searchengine/SearchEngineClient.java:22)

注意：Schema 里没有声明索引，或者构建时没有生成向量字段，向量检索就不会有结果。

## 7. 检索流程

OpenSPG 的检索不是单一接口，而是四类能力。

### 7.1 Search API

API 入口：

- `GET /public/v1/search/spgType`
- `POST /public/v1/search/text`
- `POST /public/v1/search/vector`
- `POST /public/v1/search/custom`

源码：

- [SearchController.java](/home/junochan/workspace/openspg/server/api/http-server/src/main/java/com/antgroup/openspg/server/api/http/server/openapi/SearchController.java:35)
- [SearchManagerImpl.java](/home/junochan/workspace/openspg/server/biz/service/src/main/java/com/antgroup/openspg/server/biz/service/impl/SearchManagerImpl.java:39)

内部映射：

|    API     |       Query 类型        |        适合场景        |
|------------|-----------------------|--------------------|
| `/spgType` | `MatchQuery(id/name)` | 按 ID 或名称找实体        |
| `/text`    | `FullTextSearchQuery` | 文本关键词检索            |
| `/vector`  | `VectorSearchQuery`   | 语义召回、实体链接、Chunk 检索 |
| `/custom`  | `CustomSearchQuery`   | 后端自定义查询            |

SearchManager 会根据 `projectId` 找到项目的 graph/search URL，再通过 `SearchEngineClientDriverManager` 获取对应 client。

### 7.2 Query API

API：

- `POST /public/v1/query/spgType`

用途：

- 已知 `spgType` 和一批 ID，批量查询点属性。
- 适合详情页、召回后的实体补全、上层服务二次读取。

源码：

- [QueryController.java](/home/junochan/workspace/openspg/server/api/http-server/src/main/java/com/antgroup/openspg/server/api/http/server/openapi/QueryController.java:32)
- [QueryManagerImpl.java](/home/junochan/workspace/openspg/server/biz/service/src/main/java/com/antgroup/openspg/server/biz/service/impl/QueryManagerImpl.java:39)

内部会构造 `BatchVertexLPGRecordQuery`，从图存储批量读点，再转成 `SPGTypeInstance`。

### 7.3 Graph API

API：

- `GET /public/v1/graph/allLabels`
- `POST /public/v1/graph/getPageRankScores`
- `POST /public/v1/graph/upsertVertex`
- `POST /public/v1/graph/upsertEdge`
- `POST /public/v1/graph/deleteVertex`
- `POST /public/v1/graph/deleteEdge`
- `POST /public/v1/graph/writerGraph`

源码：

- [GraphController.java](/home/junochan/workspace/openspg/server/api/http-server/src/main/java/com/antgroup/openspg/server/api/http/server/openapi/GraphController.java:62)
- [GraphManagerImpl.java](/home/junochan/workspace/openspg/server/biz/service/src/main/java/com/antgroup/openspg/server/biz/service/impl/GraphManagerImpl.java:35)

它更偏图数据库操作：

- 点边增删改。
- 查询所有 labels。
- PageRank。
- 写入完整 `SubGraphRecord`。

### 7.4 Reasoner API

API：

- `POST /public/v1/reason/run`
- `POST /public/v1/reason/thinker`
- `GET /public/v1/reason/schema`

源码：

- [ReasonController.java](/home/junochan/workspace/openspg/server/api/http-server/src/main/java/com/antgroup/openspg/server/api/http/server/openapi/ReasonController.java:35)
- [ReasonerManagerImpl.java](/home/junochan/workspace/openspg/server/biz/service/src/main/java/com/antgroup/openspg/server/biz/service/impl/ReasonerManagerImpl.java:36)

Reasoner 执行链路：

```mermaid
flowchart LR
    A[DSL/KGDSL] --> B[OpenSPGDslParser]
    B --> C[Unresolved Logical Plan]
    C --> D[Logical Planner]
    D --> E[Physical Planner]
    E --> F[Runner]
    F --> G[CloudExtGraphState]
    G --> H[GraphStore]
```

关键源码：

- DSL Parser：[OpenSPGDslParser.scala](/home/junochan/workspace/openspg/reasoner/kgdsl-parser/src/main/scala/com/antgroup/openspg/reasoner/parser/OpenSPGDslParser.scala:56)
- Session 链路：[KGReasonerSession.scala](/home/junochan/workspace/openspg/reasoner/runner/runner-common/src/main/scala/com/antgroup/openspg/reasoner/session/KGReasonerSession.scala:89)
- Logical Planner：[LogicalPlanner.scala](/home/junochan/workspace/openspg/reasoner/lube-logical/src/main/scala/com/antgroup/openspg/reasoner/lube/logical/planning/LogicalPlanner.scala:41)
- Physical Planner：[PhysicalPlanner.scala](/home/junochan/workspace/openspg/reasoner/lube-physical/src/main/scala/com/antgroup/openspg/reasoner/lube/physical/planning/PhysicalPlanner.scala:40)
- 图存储桥接：[CloudExtGraphState.java](/home/junochan/workspace/openspg/reasoner/warehouse/cloudext-warehouse/src/main/java/com/antgroup/openspg/reasoner/warehouse/cloudext/CloudExtGraphState.java:50)

Reasoner 适合：

- 多跳图模式查询。
- 规则推理。
- 基于 schema 语义的路径展开。
- 上层 KAG 逻辑形式查询。

## 8. 接入路线图

### 8.1 外部系统接入结构化数据

推荐路线：

1. 定义并发布 Schema。
2. 准备字段映射规则。
3. 小规模验证时，用 `/graph/upsertVertex`、`/graph/upsertEdge` 直接写入。
4. 大规模批处理时，用结构化 BuilderJob 或自定义 Builder Pipeline。
5. 如果需要检索，确保 Schema 中相关字段有文本或向量索引。
6. 用 `/search/text`、`/search/vector`、`/query/spgType` 验证数据。

### 8.2 外部系统接入非结构化数据

推荐路线：

1. 定义 `Chunk`、业务实体、业务事件、关系 Schema。
2. 定义需要向量化的字段，例如 `Chunk.content`、实体 `name`。
3. 通过 `/builder/kag/submit` 跑完整构建。
4. 如果已有自己的抽取服务，直接生成 `SubGraphRecord` 并调用 `/graph/writerGraph`。
5. 用 `/search/vector` 检索 Chunk 或实体。
6. 用 `/reason/run` 验证图路径和规则推理。

### 8.3 上层问答或 RAG 接入

常见组合：

- 实体链接：`/search/vector` 查询实体 `name` 向量。
- 图扩展：`/reason/run` 或 GraphStore 一跳查询。
- 原文召回：`/search/vector` 查询 `Chunk.content`。
- 详情补全：`/query/spgType` 批量取实体属性。
- 排序增强：`/graph/getPageRankScores`。

如果使用 KAG，KAG 的 solver 会把这些能力包装成 `kg_cs_open_spg`、`kg_fr_*`、`vector_chunk_retriever`、`ppr_chunk_retriever` 等工具；OpenSPG 侧提供底层图、搜索和 Reasoner 能力。

## 9. 常见修改点

### 9.1 新增 Builder 节点

需要改这些地方：

1. 在 [NodeTypeEnum.java](/home/junochan/workspace/openspg/builder/model/src/main/java/com/antgroup/openspg/builder/model/pipeline/enums/NodeTypeEnum.java:16) 增加类型。
2. 在 `builder/model/.../pipeline/config` 增加节点配置。
3. 在 `builder/core/.../logical` 增加 logical node。
4. 在 [LogicalPlan.java](/home/junochan/workspace/openspg/builder/core/src/main/java/com/antgroup/openspg/builder/core/logical/LogicalPlan.java:84) 注册解析。
5. 在 `builder/core/.../physical/process` 或 `builder/runner/local/.../source|sink` 增加物理实现。
6. 在 [PhysicalPlan.java](/home/junochan/workspace/openspg/builder/core/src/main/java/com/antgroup/openspg/builder/core/physical/PhysicalPlan.java:92) 注册物理解析。
7. 如果走产品化任务，还要改 Scheduler translator 和 task。

### 9.2 新增数据源

Java Builder 路径：

- 新增 `BaseSourceReader` 实现。
- 在 `SourceReaderFactory` 注册。
- 增加对应 node config 和 logical node。

KAG Builder 路径：

- 新增或修改 Reader/Scanner 任务。
- 如在 Python/KAG 侧实现 reader，需要确认 Pemja 的 `python.exec`、`python.paths`、`python.env` 配置。

### 9.3 新增图存储后端

需要实现：

- `GraphStoreClientDriver`
- `GraphStoreClient`
- `LPGDataDefinitionService`
- `LPGDataManipulationService`
- `LPGDataQueryService`

参考：

- Neo4j 实现：`cloudext/impl/graph-store/neo4j`
- TuGraph 实现：`cloudext/impl/graph-store/tugraph`

还要确认：

- URL scheme 能被 `GraphStoreClientDriverManager` 识别。
- Schema alter 能创建/修改点边类型。
- `SPGRecordManipulateCmd` 能转换成后端点边。
- Reasoner 的 `CloudExtGraphState` 能通过 query service 读取。

### 9.4 新增搜索后端或搜索能力

需要实现：

- `SearchEngineClient`
- `IdxDataQueryService`
- Schema 同步。
- 记录写入。
- `MatchQuery`、`FullTextSearchQuery`、`VectorSearchQuery`、`CustomSearchQuery` 的执行。

如果新增一种查询类型，需要同步修改：

- search model。
- `SearchManagerImpl` 或新增 manager 方法。
- Controller 请求 DTO。
- 后端 search client。

### 9.5 修改非结构化抽取

如果是在 OpenSPG Java 侧：

- 看 `LLMBasedExtractProcessor`
- 看 `LLMNlExtractProcessor`
- 看 `UserDefinedExtractProcessor`
- 看 `ExtractPostProcessor`

如果是在 KAG/Python 侧：

- 修改 Extractor、Vectorizer、PostProcessor。
- Java 侧任务通过 `EXTRACTOR_ABC`、`VECTORIZER_ABC`、`POSTPROCESSOR_ABC` 调用。
- 注意返回必须能反序列化成 `SubGraphRecord`。

### 9.6 修改 Reasoner 能力

从易到难：

1. 只改查询：改调用方生成的 DSL。
2. 增加内置函数：看 `reasoner/udf`。
3. 改语法：改 [KGDSL.g4](/home/junochan/workspace/openspg/reasoner/kgdsl-parser/src/main/antlr4/com/antgroup/openspg/reasoner/KGDSL.g4:13) 和 parser。
4. 改逻辑计划：改 `reasoner/lube-logical`。
5. 改物理执行：改 `reasoner/lube-physical` 和 runner。
6. 改图读取：改 `CloudExtGraphState` 或后端 query service。

## 10. 本地源码服务启动方式

为了后续改源码和上线前验证，当前推荐在不关闭原服务的情况下启动第二个本地源码服务：

- 原 Docker 服务：`http://127.0.0.1:8887/`，保持给其他用户使用。
- 本地源码服务：`http://127.0.0.1:18887/`，由 host Java 8 直接运行。
- Docker 继续提供 MySQL、Neo4j、MinIO；源码服务只替换 Java 模块和前端静态资源。

第一次准备环境：

```bash
cd /home/junochan/workspace/openspg
./scripts/local-openspg.sh bootstrap
./scripts/local-openspg.sh build
./scripts/local-openspg.sh start
```

后续改完源码后：

```bash
cd /home/junochan/workspace/openspg
./scripts/local-openspg.sh restart
```

常用命令：

```bash
./scripts/local-openspg.sh status
./scripts/local-openspg.sh logs
./scripts/local-openspg.sh stop
```

MySQL、Neo4j、MinIO 地址不再改启动脚本，也不要求本机存在对应 Docker 容器。改 Spring
Boot 外部配置文件即可：

```text
/home/junochan/workspace/openspg/runtime/local-server/application-local.properties
```

脚本第一次启动时会自动生成本机 Docker 默认配置。部署到其他服务器时修改这个文件：

```properties
server.repository.impl.jdbc.host=127.0.0.1
server.repository.impl.jdbc.port=3308
server.repository.impl.jdbc.password=openspg

cloudext.graphstore.url=neo4j://127.0.0.1:7687?user=neo4j&password=neo4j@openspg&database=neo4j
cloudext.searchengine.url=neo4j://127.0.0.1:7687?user=neo4j&password=neo4j@openspg&database=neo4j
cloudext.objectstorage.url=minio://127.0.0.1:19000?accessKey=minio&secretKey=minio@openspg
```

也可以通过 `OPENSPG_CONFIG_FILE=/path/to/application-local.properties` 指定其他配置文件。
脚本会用 `--spring.config.additional-location=file:<配置文件>` 交给 Spring Boot 读取。

这个启动方式会从固定 digest 的官方镜像提取完整 runtime，保留开源仓库无法构建的
`openspgapp` 内部模块，再把本地 Maven 构建出的模块按 Maven 坐标整体替换进去。它还会
把容器里的前端静态资源同步到本地源码目录，避免后续重新组装时前端资源丢失。

本地源码服务默认禁用 Scheduler 执行，避免和 `8887` 上的原服务抢同一批任务。只做检索接口
验证时保持默认即可；等切换为唯一服务时再显式打开 Scheduler。

## 11. 排障清单

### 11.1 写入成功但查询不到

优先检查：

- label 是否带 namespace。
- Schema 是否已发布成功。
- 图存储 URL 是否是当前项目的 URL。
- 写入的是点边还是只写了中间对象。
- 查询使用的 `spgType` 和写入 label 是否一致。

### 11.2 文本或向量检索没结果

优先检查：

- Schema 属性是否配置了文本或向量索引。
- 构建链路是否执行了 Vectorizer。
- 向量字段名是否和 `propertyKey` 对上。
- SearchEngine schema 是否同步成功。
- SearchEngine record 是否写入成功。

### 11.3 非结构化构建失败

优先检查：

- Scheduler task trace log。
- 对象存储中间文件是否存在。
- `python.exec`、`python.paths`、`python.env` 是否正确。
- Pemja 调用的 Python 组件是否可导入。
- Extractor 输出是否符合 `SubGraphRecord`。
- Writer 阶段是否因为 label/schema 不存在失败。

### 11.4 Reasoner 查询没结果

优先检查：

- DSL 中的 label、关系名、属性名是否与 Schema 一致。
- 参数是否正确传入。
- 图中是否确实存在对应点边。
- Reasoner 使用的 graphStoreUrl 是否正确。
- 一跳查询后端是否实现完整。

## 12. 最短实践路径

如果只是想快速把系统接起来：

1. 用 `/schema/alterSchema` 发布实体、关系、Chunk Schema。
2. 结构化数据先用 `/graph/upsertVertex` 和 `/graph/upsertEdge` 打通。
3. 非结构化数据先让抽取服务产出 `SubGraphRecord`，用 `/graph/writerGraph` 打通。
4. 需要语义召回时，加向量字段并跑 Vectorizer。
5. 查询实体详情用 `/query/spgType`。
6. 搜索用 `/search/text` 或 `/search/vector`。
7. 多跳或规则查询用 `/reason/run`。
8. 批量化、可观测、可重试后，再接 BuilderJob/Scheduler。

## 13. 源码导航

|        目标         |                                  入口                                   |
|-------------------|-----------------------------------------------------------------------|
| Schema API        | `server/api/http-server/.../SchemaController.java`                    |
| Schema 发布流程       | `server/core/schema/service/.../SchemaAlterPipeline.java`             |
| Builder 节点枚举      | `builder/model/.../NodeTypeEnum.java`                                 |
| Builder 逻辑计划      | `builder/core/.../logical/LogicalPlan.java`                           |
| Builder 物理计划      | `builder/core/.../physical/PhysicalPlan.java`                         |
| 本地 Builder Runner | `builder/runner/local/.../LocalBuilderRunner.java`                    |
| 图写入 Sink          | `builder/runner/local/.../GraphStoreSinkWriter.java`                  |
| 非结构化 DAG          | `server/core/scheduler/service/.../KagBuilderTranslate.java`          |
| 结构化 DAG           | `server/core/scheduler/service/.../KagStructureBuilderTranslate.java` |
| Search API        | `server/api/http-server/.../SearchController.java`                    |
| Graph API         | `server/api/http-server/.../GraphController.java`                     |
| Query API         | `server/api/http-server/.../QueryController.java`                     |
| Reason API        | `server/api/http-server/.../ReasonController.java`                    |
| GraphStore 接口     | `cloudext/interface/graph-store/...`                                  |
| SearchEngine 接口   | `cloudext/interface/search-engine/...`                                |
| Reasoner DSL      | `reasoner/kgdsl-parser/.../KGDSL.g4`                                  |

