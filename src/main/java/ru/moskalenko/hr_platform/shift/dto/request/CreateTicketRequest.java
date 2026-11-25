package ru.moskalenko.hr_platform.shift.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest (

        @NotBlank(message = "Название тикета не может быть пустым")
        @Size(max = 200, message = "Название тикета не должно превышать 200 символов")
        String title,

        String description

){}
