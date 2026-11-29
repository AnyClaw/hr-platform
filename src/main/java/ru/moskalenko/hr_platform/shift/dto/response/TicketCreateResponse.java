package ru.moskalenko.hr_platform.shift.dto.response;

import ru.moskalenko.hr_platform.shift.enums.TicketStatus;

import java.time.Instant;

public record TicketCreateResponse(
        Integer id,
        String title,
        String description,
        TicketStatus status,
        Integer shiftId,
        Instant createdAt
) {}
