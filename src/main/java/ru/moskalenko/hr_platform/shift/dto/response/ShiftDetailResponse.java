package ru.moskalenko.hr_platform.shift.dto.response;

import ru.moskalenko.hr_platform.shared.enums.ShiftStatus;
import ru.moskalenko.hr_platform.user.dto.UserShortResponse;

import java.time.Instant;
import java.util.List;

public record ShiftDetailResponse(
        Integer id,
        String title,
        String description,
        Instant startDatetime,
        Instant endDatetime,
        Integer requiredPeople,
        ShiftStatus status,
        Instant createdAt,
        UserShortResponse createdBy,
        List<TicketDetailResponse> tickets,
        List<BookingInShiftResponse> bookings,
        Integer bookedCount,
        Integer availableSlots,
        Boolean canBook,
        Integer totalProgressPercent
) {}
