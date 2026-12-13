package ru.moskalenko.hr_platform.shift.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.moskalenko.hr_platform.shared.enums.ShiftStatus;
import ru.moskalenko.hr_platform.user.dto.UserShortResponse;

import java.time.Instant;

@Schema(description = "Элемент списка смен")
public record ShiftListItemResponse(
        @Schema(example = "1")
        Integer id,

        @Schema(example = "Дежурство в деканате")
        String title,

        @Schema(nullable = true)
        String description,

        @Schema(example = "2026-12-08T06:00:00Z")
        Instant startDatetime,

        @Schema(example = "2026-12-08T15:00:00Z")
        Instant endDatetime,

        @Schema(example = "2")
        Integer requiredPeople,

        @Schema(example = "1")
        Integer bookedCount,

        @Schema(example = "1")
        Integer availableSlots,

        @Schema(
                description = "Вычисляемый статус: AVAILABLE превращается в FILLED при отсутствии мест",
                example = "AVAILABLE"
        )
        ShiftStatus status,

        @Schema(example = "2026-12-01T10:00:00Z")
        Instant createdAt,

        @Schema(nullable = true)
        UserShortResponse createdBy,

        @Schema(description = "Может ли текущий пользователь забронировать смену")
        Boolean canBook
) {}