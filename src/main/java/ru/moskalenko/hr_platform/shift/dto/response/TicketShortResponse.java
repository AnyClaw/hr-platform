package ru.moskalenko.hr_platform.shift.dto.response;

import ru.moskalenko.hr_platform.shared.enums.TicketStatus;

public record TicketShortResponse(Integer id, String title, String description, TicketStatus status) {}
