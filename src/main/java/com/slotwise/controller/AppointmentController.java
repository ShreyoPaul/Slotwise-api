
package com.slotwise.controller;

import com.slotwise.dto.ApiErrorResponse;
import com.slotwise.dto.AppointmentRequest;
import com.slotwise.dto.AppointmentResponse;
import com.slotwise.dto.RescheduleRequest;
import com.slotwise.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@Tag(name = "Appointments", description = "Appointment booking and management APIs")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    @Operation(
            summary = "Create an appointment",
            description = "Books a new appointment for a provider. Prevents overlapping bookings."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Appointment successfully created",
                    content = @Content(schema = @Schema(implementation = AppointmentResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request or appointment slot unavailable",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Provider not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public ResponseEntity<AppointmentResponse> createAppointment(
            @Valid @RequestBody AppointmentRequest request) {

        AppointmentResponse response = appointmentService.createAppointment(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    @Operation(
            summary = "Get all appointments",
            description = "Retrieves all appointments."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Appointments retrieved successfully",
                    content = @Content(array = @ArraySchema(
                            schema = @Schema(implementation = AppointmentResponse.class)
                    ))
            )
    })
    public ResponseEntity<List<AppointmentResponse>> getAllAppointments() {

        List<AppointmentResponse> responses = appointmentService.getAllAppointments();

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get appointment by ID",
            description = "Retrieves a specific appointment using its ID."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Appointment retrieved successfully",
                    content = @Content(schema = @Schema(implementation = AppointmentResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Appointment not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public ResponseEntity<AppointmentResponse> getAppointmentById(
            @Parameter(description = "ID of the appointment", example = "1")
            @PathVariable Long id) {

        AppointmentResponse response = appointmentService.getAppointmentById(id);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/cancel")
    @Operation(
            summary = "Cancel an appointment",
            description = "Cancels an appointment if its current status is BOOKED."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Appointment successfully cancelled",
                    content = @Content(schema = @Schema(implementation = AppointmentResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Appointment cannot be cancelled in its current state",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Appointment not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public ResponseEntity<AppointmentResponse> cancelAppointment(
            @Parameter(description = "ID of the appointment", example = "1")
            @PathVariable Long id) {

        AppointmentResponse response = appointmentService.cancelAppointment(id);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/reschedule")
    @Operation(
            summary = "Reschedule an appointment",
            description = "Updates the start and end time of an existing booked appointment."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Appointment successfully rescheduled",
                    content = @Content(schema = @Schema(implementation = AppointmentResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid time or appointment slot unavailable",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Appointment not found",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public ResponseEntity<AppointmentResponse> rescheduleAppointment(
            @Parameter(description = "ID of the appointment", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody RescheduleRequest request) {

        AppointmentResponse response = appointmentService.rescheduleAppointment(id, request);

        return ResponseEntity.ok(response);
    }
}
