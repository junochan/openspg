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
 * or implied.
 */

package com.antgroup.openspg.builder.model.pipeline

import com.antgroup.openspg.builder.model.pipeline.config.GraphStoreSinkNodeConfig
import com.antgroup.openspg.builder.model.pipeline.enums.NodeTypeEnum
import com.antgroup.openspg.common.constants.BuilderConstant
import com.antgroup.openspg.server.common.model.bulider.BuilderJob
import spock.lang.Specification

class PipelineUtilsTest extends Specification {

    def "kag default pipeline uses generic graph sink"() {
        given:
        def job = new BuilderJob()
        job.fileUrl = "file:///tmp/test.txt"
        job.extension = """{"${BuilderConstant.EXTRACT_CONFIG}":{"${BuilderConstant.AUTO_WRITE}":false}}"""

        when:
        def pipeline = PipelineUtils.getKagDefaultPipeline(job)
        def sink = pipeline.nodes.find { it.name == "Writer" }

        then:
        sink.type == NodeTypeEnum.GRAPH_SINK
        sink.nodeConfig instanceof GraphStoreSinkNodeConfig
        !sink.nodeConfig.isWriter
    }
}
