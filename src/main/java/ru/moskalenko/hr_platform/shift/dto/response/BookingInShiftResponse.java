package ru.moskalenko.hr_platform.shift.dto.response;

import ru.moskalenko.hr_platform.booking.enums.BookingStatus;

import java.time.Instant;

public record BookingInShiftResponse(
        Integer id, Integer userId, String userName, BookingStatus status,
        Instant bookedAt, Instant startedAt, Instant finishedAt
) {}
