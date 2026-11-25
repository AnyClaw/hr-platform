package ru.moskalenko.hr_platform.booking.dto;

import ru.moskalenko.hr_platform.booking.enums.BookingStatus;

import java.time.Instant;

public record BookingResponse(
        Integer id,
        Integer userId,
        Integer shiftId,
        Instant bookedAt,
        BookingStatus status,
        String message
) {}