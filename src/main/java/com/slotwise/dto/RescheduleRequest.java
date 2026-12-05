
package com.slotwise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request payload for rescheduling an existing appointment")
public class RescheduleRequest {

    @Schema(description = "New appointment start date and time", example = "2027-01-16T10:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Start time is required")
    @Future(message = "Start time must be in the future")
    private LocalDateTime startTime;

    @Schema(description = "New appointment end date and time", example = "2027-01-16T11:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "End time is required")
    private LocalDateTime endTime;

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }
}
