package org.xolo.taskforge.api.dto;

import java.util.UUID;

public record JobResponse(
        UUID jobId,
        String status
) {}