package org.xolo.taskforge.api.dto;

public record DocumentRequest(
        String title,
        String content
) {}