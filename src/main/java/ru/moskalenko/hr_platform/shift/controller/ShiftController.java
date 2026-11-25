package ru.moskalenko.hr_platform.shift.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.moskalenko.hr_platform.shift.dto.request.CreateShiftRequest;
import ru.moskalenko.hr_platform.shift.dto.request.CreateTicketRequest;
import ru.moskalenko.hr_platform.shift.dto.response.ShiftCreateResponse;
import ru.moskalenko.hr_platform.shift.dto.response.ShiftDetailResponse;
import ru.moskalenko.hr_platform.shift.dto.response.TicketCreateResponse;
import ru.moskalenko.hr_platform.shift.service.ShiftService;
import ru.moskalenko.hr_platform.user.entity.User;
import ru.moskalenko.hr_platform.web.annotation.ApiBadRequestResponse;
import ru.moskalenko.hr_platform.web.annotation.ApiForbiddenResponse;
import ru.moskalenko.hr_platform.web.annotation.ApiUnauthorizedResponse;

@RestController
@RequestMapping("/api/shifts")
@RequiredArgsConstructor
public class ShiftController {

    private final ShiftService shiftService;

    @PostMapping
    @PreAuthorize("hasAuthority('MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Добавление смены")
    @ApiResponse(
            responseCode = "201", description = "Смена успешно добавлена",
            content = @Content(schema = @Schema(implementation = ShiftCreateResponse.class))
    )
    @ApiBadRequestResponse
    @ApiUnauthorizedResponse
    @ApiForbiddenResponse
    public ShiftCreateResponse createShift(
            @Valid @RequestBody CreateShiftRequest request,
            @AuthenticationPrincipal User currentUser
    ) {
        return shiftService.create(request, currentUser);
    }

    @PostMapping("/{shiftId}/tickets")
    @PreAuthorize("hasAuthority('MANAGER')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Добавление тикета")
    @ApiResponse(
            responseCode = "201", description = "Тикет успешно добавлен",
            content = @Content(schema = @Schema(implementation = ShiftCreateResponse.class))
    )
    @ApiBadRequestResponse
    @ApiUnauthorizedResponse
    @ApiForbiddenResponse
    public TicketCreateResponse createTicket(
            @PathVariable Integer shiftId, @Valid @RequestBody CreateTicketRequest request
    ){
        return shiftService.addTicket(shiftId, request);
    }

    @GetMapping("/{shiftId}")
    @Operation(summary = "Просмотр смены")
    @ApiResponse(
            responseCode = "200", description = "Информация о смене успешно получена",
            content = @Content(schema = @Schema(implementation = ShiftDetailResponse.class))
    )
    @ApiBadRequestResponse
    public ShiftDetailResponse getDetails(
            @PathVariable Integer shiftId, @AuthenticationPrincipal User currentUser){
        return shiftService.getDetails(shiftId, currentUser);
    }
}
