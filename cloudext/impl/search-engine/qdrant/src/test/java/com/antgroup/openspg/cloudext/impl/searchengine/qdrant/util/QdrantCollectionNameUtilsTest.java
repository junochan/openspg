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

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class QdrantCollectionNameUtilsTest {

  @Test
  void shouldBuildCollectionNameWithPrefixAndNamespace() {
    assertEquals(
        "openspg_smartims_index__chunk",
        QdrantCollectionNameUtils.toCollectionName("openspg", "SmartIMS", "Index._Chunk"));
  }

  @Test
  void shouldBuildCollectionNameWithoutBlankNamespace() {
    assertEquals(
        "openspg_person", QdrantCollectionNameUtils.toCollectionName("openspg", null, "Person"));
  }

  @Test
  void shouldSelectOnlyCollectionsForPrefixAndNamespace() {
    List<String> collectionNames =
        Arrays.asList(
            "openspg_smartims_person",
            "openspg_smartims_company",
            "openspg_other_person",
            "other_smartims_person",
            "openspg_smartims2_person");

    assertEquals(
        Arrays.asList("openspg_smartims_person", "openspg_smartims_company"),
        QdrantCollectionNameUtils.filterCollectionNames("OpenSPG", "SmartIMS", collectionNames));
  }
}
