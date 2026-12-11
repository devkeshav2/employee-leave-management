
package com.learning.leavemanagement.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
public class BpmnDiagramController {

    @GetMapping(
            value = "/api/bpmn/diagram",
            produces = "application/xml"
    )
    public String getDiagram() throws IOException {

        ClassPathResource resource =
                new ClassPathResource(
                        "processes/leave-request.bpmn20.xml"
                );

        return StreamUtils.copyToString(
                resource.getInputStream(),
                StandardCharsets.UTF_8
        );
    }
}
