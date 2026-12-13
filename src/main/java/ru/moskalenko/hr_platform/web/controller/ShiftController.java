package ru.moskalenko.hr_platform.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.moskalenko.hr_platform.shared.enums.ShiftStatus;
import ru.moskalenko.hr_platform.shift.dto.ShiftListPage;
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

import java.time.Instant;

@RestController
@RequestMapping("/api/shifts")
@RequiredArgsConstructor
@Tag(name = "Shifts")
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
    @ApiUnauthorizedResponse
    public ShiftDetailResponse getDetails(
            @PathVariable Integer shiftId, @AuthenticationPrincipal User currentUser){
        return shiftService.getDetails(shiftId, currentUser);
    }

    @GetMapping
    @Operation(
            summary = "Список смен",
            description = """
                Возвращает опубликованные смены с фильтрацией и пагинацией.
                Завершённые и отменённые смены не возвращаются.
                Фильтр onlyEligible доступен только студентам.
                """
    )
    @ApiResponse(
            responseCode = "200", description = "Список смен успешно получен",
            content = @Content(schema = @Schema(implementation = ShiftListPage.class))
    )
    @ApiBadRequestResponse
    @ApiUnauthorizedResponse
    public ShiftListPage getShifts(
            @Parameter(description = "Поиск по названию и описанию")
            @RequestParam(required = false) String search,

            @Parameter(description = "Фильтр по статусу")
            @RequestParam(required = false) ShiftStatus status,

            @Parameter(description = "Начало периода (включительно), ISO 8601", example = "2026-12-01T00:00:00Z")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,

            @Parameter(description = "Конец периода (включительно), ISO 8601", example = "2026-12-31T23:59:59Z")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,

            @Parameter(description = "Только смены со свободными местами")
            @RequestParam(required = false) Boolean onlyAvailable,

            @Parameter(description = "Только смены, доступные текущему студенту")
            @RequestParam(required = false) Boolean onlyEligible,

            @Parameter(description = "Номер страницы (с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Размер страницы (1..100)", example = "20")
            @RequestParam(defaultValue = "20") int size,

            @AuthenticationPrincipal User currentUser
    ) {
        return ShiftListPage.from(
                shiftService.getShifts(search, status, from, to, onlyAvailable, onlyEligible, currentUser, page, size)
        );
    }
}
