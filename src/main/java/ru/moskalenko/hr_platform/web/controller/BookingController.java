package ru.moskalenko.hr_platform.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ru.moskalenko.hr_platform.booking.dto.BookingResponse;
import ru.moskalenko.hr_platform.booking.service.BookingService;
import ru.moskalenko.hr_platform.user.entity.User;
import ru.moskalenko.hr_platform.web.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Bookings")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/shifts/{shiftId}/book")
    @PreAuthorize("hasAuthority('STUDENT')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Бронирование смены")
    @ApiResponse(
            responseCode = "201", description = "Смена успешно забронирована",
            content = @Content(schema = @Schema(implementation = BookingResponse.class))
    )
    @ApiBadRequestResponse
    @ApiUnauthorizedResponse
    @ApiForbiddenResponse
    @ApiConflictResponse
    public BookingResponse bookShift(
            @PathVariable Integer shiftId, @AuthenticationPrincipal User currentUser
    ) {
        return bookingService.book(shiftId, currentUser);
    }
}
