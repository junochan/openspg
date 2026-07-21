/*
 * Copyright 2023 OpenSPG Authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */

package com.antgroup.openspg.cloudext.impl.searchengine.qdrant.util;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.util.StringUtils;

public final class QdrantCollectionNameUtils {

  private QdrantCollectionNameUtils() {}

  public static String toCollectionName(String prefix, String namespace, String idxName) {
    return Arrays.asList(prefix, namespace, idxName).stream()
        .filter(StringUtils::hasText)
        .map(QdrantCollectionNameUtils::normalize)
        .collect(Collectors.joining("_"));
  }

  private static String normalize(String value) {
    return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "_");
  }
}
