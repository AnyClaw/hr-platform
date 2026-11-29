package ru.moskalenko.hr_platform.shift.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

@Schema(name = "ShiftPage", description = "Постраничный ответ со списком смен")
public record ShiftPage(

        @Schema(description = "Список смен на текущей странице")
        List<ShiftResponseDto> content,

        @Schema(description = "Метаданные пагинации")
        PageMetadata page
) {
    public static ShiftPage from(Page<ShiftResponseDto> page) {
        return new ShiftPage(
                page.getContent(),
                new ShiftPage.PageMetadata(
                        page.getSize(),
                        page.getNumber(),
                        page.getTotalElements(),
                        page.getTotalPages()
                )
        );
    }

    @Schema(name = "PageMetadata")
    public record PageMetadata(
            @Schema(example = "20") int size,
            @Schema(example = "0") int number,
            @Schema(example = "2") long totalElements,
            @Schema(example = "1") int totalPages
    ) {}
}
