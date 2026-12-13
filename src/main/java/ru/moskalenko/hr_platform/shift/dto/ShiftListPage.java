package ru.moskalenko.hr_platform.shift.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;
import ru.moskalenko.hr_platform.shift.dto.response.ShiftListItemResponse;

import java.util.List;

@Schema(name = "ShiftListPage", description = "Постраничный ответ со списком смен")
public record ShiftListPage(
        List<ShiftListItemResponse> content,
        PageMetadata page
) {
    public static ShiftListPage from(Page<ShiftListItemResponse> page) {
        return new ShiftListPage(
                page.getContent(),
                new PageMetadata(page.getSize(), page.getNumber(),
                        page.getTotalElements(), page.getTotalPages())
        );
    }

    @Schema(name = "ShiftListPageMetadata")
    public record PageMetadata(
            @Schema(example = "20") int size,
            @Schema(example = "0") int number,
            @Schema(example = "42") long totalElements,
            @Schema(example = "3") int totalPages
    ) {}
}