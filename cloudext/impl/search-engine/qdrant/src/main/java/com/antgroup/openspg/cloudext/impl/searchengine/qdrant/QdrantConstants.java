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
