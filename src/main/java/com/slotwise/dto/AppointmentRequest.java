
package com.slotwise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

@Schema(description = "Request payload for booking a new appointment")
public class AppointmentRequest {

    @Schema(description = "Name of the customer", example = "Rahul Sharma", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String customerName;

    @Schema(description = "ID of the provider", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    @Positive
    private Long providerId;

    @Schema(description = "Type of service requested", example = "General Consultation", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String serviceName;

    @Schema(description = "Appointment start date and time", example = "2027-01-15T10:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    @Future(message = "Start time must be in the future")
    private LocalDateTime startTime;

    @Schema(description = "Appointment end date and time", example = "2027-01-15T11:00:00", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private LocalDateTime endTime;

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Long getProviderId() {
        return providerId;
    }

    public void setProviderId(Long providerId) {
        this.providerId = providerId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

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
