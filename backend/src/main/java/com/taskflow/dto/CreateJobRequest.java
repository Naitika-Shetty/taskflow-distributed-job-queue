
package com.taskflow.dto;

import com.taskflow.entity.JobPriority;

import jakarta.validation.constraints.NotBlank;

public record CreateJobRequest(
    @NotBlank(message = "Job type is required")
    String jobType,

    @NotBlank(message = "Payload is required")
    String payload,

    JobPriority priority
) {
}
