package ru.moskalenko.hr_platform.shift.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.List;

public record CreateShiftRequest(

        @NotBlank(message = "Название не может быть пустым")
        @Size(max = 200, message = "Название не должно превышать 200 символов")
                String title,

        String description,

        @NotNull(message = "Время начала обязательно")
        @Future(message = "Время начала должно быть в будущем")
        Instant startDatetime,

        @NotNull(message = "Время окончания обязательно")
        @Future(message = "Время окончания должно быть в будущем")
        Instant endDatetime,

        @NotNull(message = "Количество человек обязательно")
        @Min(value = 1, message = "Нужен хотя бы один человек")
        Integer requiredPeople,

        @Valid
        List<CreateTicketRequest> tickets
) {
}
