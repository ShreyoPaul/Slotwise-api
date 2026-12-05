
package com.slotwise.dto;

import com.slotwise.entity.AppointmentStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Response containing appointment details")
public class AppointmentResponse {

    @Schema(description = "Unique appointment ID", example = "101")
    private final Long id;

    @Schema(description = "Customer name", example = "Rahul Sharma")
    private final String customerName;

    @Schema(description = "Provider ID", example = "1")
    private final Long providerId;

    @Schema(description = "Service requested", example = "General Consultation")
    private final String serviceName;

    @Schema(description = "Appointment start date and time", example = "2027-01-15T10:00:00")
    private final LocalDateTime startTime;

    @Schema(description = "Appointment end date and time", example = "2027-01-15T11:00:00")
    private final LocalDateTime endTime;

    @Schema(description = "Current appointment status", example = "BOOKED")
    private final AppointmentStatus status;

    public AppointmentResponse(
            Long id,
            String customerName,
            Long providerId,
            String serviceName,
            LocalDateTime startTime,
            LocalDateTime endTime,
            AppointmentStatus status) {

        this.id = id;
        this.customerName = customerName;
        this.providerId = providerId;
        this.serviceName = serviceName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public Long getId() { return id; }
    public String getCustomerName() { return customerName; }
    public Long getProviderId() { return providerId; }
    public String getServiceName() { return serviceName; }
    public LocalDateTime getStartTime() { return startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public AppointmentStatus getStatus() { return status; }
}
