package org.xolo.taskforge.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.xolo.taskforge.api.dto.DocumentRequest;
import org.xolo.taskforge.api.dto.JobResponse;
import org.xolo.taskforge.api.service.JobProducer;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

    private final JobProducer producer;

    public DocumentController(JobProducer producer) {
        this.producer = producer;
    }

    @PostMapping
    public ResponseEntity<JobResponse> submit(
            @RequestBody DocumentRequest request
    ) {
        if (request.title() == null ||
                request.title().isBlank() ||
                request.content() == null ||
                request.content().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Title and content are required"
            );
        }

        UUID jobId = producer.publish(
                request.title(),
                request.content()
        );

        return ResponseEntity.accepted()
                .body(new JobResponse(jobId, "QUEUED"));
    }
}