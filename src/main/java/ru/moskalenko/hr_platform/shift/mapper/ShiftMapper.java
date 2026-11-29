package ru.moskalenko.hr_platform.shift.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.moskalenko.hr_platform.booking.entity.ShiftBooking;
import ru.moskalenko.hr_platform.shared.enums.ShiftStatus;
import ru.moskalenko.hr_platform.shared.enums.TicketStatus;
import ru.moskalenko.hr_platform.shift.dto.request.CreateShiftRequest;
import ru.moskalenko.hr_platform.shift.dto.request.CreateTicketRequest;
import ru.moskalenko.hr_platform.shift.dto.response.*;
import ru.moskalenko.hr_platform.shift.entity.Shift;
import ru.moskalenko.hr_platform.shift.entity.Ticket;
import ru.moskalenko.hr_platform.user.dto.UserShortResponse;
import ru.moskalenko.hr_platform.user.entity.User;

import java.util.List;
import java.util.Map;

@Mapper(componentModel = "spring")
public interface ShiftMapper {

    // ==========================================
    // ЧАСТЬ 1: МАППИНГИ ДЛЯ СОЗДАНИЯ (MapStruct)
    // ==========================================

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true) // Ставится в @PrePersist
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "tickets", ignore = true)
    @Mapping(source = "creator", target = "createdBy")
    Shift toEntity(CreateShiftRequest request, User creator);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true) // Ставится в @PrePersist
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(source = "request.title", target = "title")
    @Mapping(source = "request.description", target = "description")
    @Mapping(source = "shift", target = "shift") // Наша JPA-связь
    Ticket toTicketEntity(CreateTicketRequest request, Shift shift);


    // ==========================================
    // ЧАСТЬ 2: РУЧНЫЕ МАППИНГИ ДЛЯ ОТВЕТОВ (Сложная логика)
    // ==========================================

    default ShiftCreateResponse toCreateResponse(Shift shift) {
        User creator = shift.getCreatedBy();
        UserShortResponse creatorDto = creator == null ? null :
                new UserShortResponse(creator.getId(), creator.getFirstName(), creator.getLastName());

        // Достаем тикеты из самой смены (благодаря CascadeType.ALL они там уже есть)
        List<TicketShortResponse> ticketDtos = shift.getTickets() == null ? List.of() :
                shift.getTickets().stream()
                        .map(t -> new TicketShortResponse(t.getId(), t.getTitle(), t.getDescription(), t.getStatus()))
                        .toList();

        return new ShiftCreateResponse(
                shift.getId(), shift.getTitle(), shift.getDescription(),
                shift.getStartDatetime(), shift.getEndDatetime(), shift.getRequiredPeople(),
                shift.getStatus(), shift.getCreatedAt(), creatorDto,
                ticketDtos, 0, shift.getRequiredPeople()
        );
    }

    default TicketCreateResponse toTicketCreateResponse(Ticket ticket) {
        return new TicketCreateResponse(
                ticket.getId(), ticket.getTitle(), ticket.getDescription(),
                ticket.getStatus(), ticket.getShift().getId(), ticket.getCreatedAt()
        );
    }

    default ShiftDetailResponse toDetailResponse(
            Shift shift, List<Ticket> tickets, Map<Integer, Long> assignedCounts,
            List<ShiftBooking> bookings, int bookedCount, int availableSlots, boolean canBook
    ) {
        User creator = shift.getCreatedBy();
        UserShortResponse creatorDto = creator == null ? null :
                new UserShortResponse(creator.getId(), creator.getFirstName(), creator.getLastName());

        List<TicketDetailResponse> ticketDtos = tickets.stream()
                .map(t -> new TicketDetailResponse(
                        t.getId(), t.getTitle(), t.getDescription(), t.getStatus(),
                        assignedCounts.getOrDefault(t.getId(), 0L).intValue()))
                .toList();

        List<BookingInShiftResponse> bookingDtos = bookings.stream()
                .map(b -> new BookingInShiftResponse(
                        b.getId(), b.getUser().getId(),
                        b.getUser().getFirstName() + " " + b.getUser().getLastName(),
                        b.getStatus(), b.getBookedAt(), b.getStartedAt(), b.getFinishedAt()))
                .toList();

        return new ShiftDetailResponse(
                shift.getId(), shift.getTitle(), shift.getDescription(),
                shift.getStartDatetime(), shift.getEndDatetime(), shift.getRequiredPeople(),
                resolveStatus(shift, availableSlots), shift.getCreatedAt(), creatorDto,
                ticketDtos, bookingDtos, bookedCount, availableSlots, canBook,
                progressPercent(tickets)
        );
    }

    // ==========================================
    // ЧАСТЬ 3: ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ
    // ==========================================

    default ShiftStatus resolveStatus(Shift shift, int availableSlots) {
        if (shift.getStatus() == ShiftStatus.AVAILABLE && availableSlots == 0) {
            return ShiftStatus.FILLED;
        }
        return shift.getStatus();
    }

    default int progressPercent(List<Ticket> tickets) {
        if (tickets == null) return 0;
        long total = tickets.stream().filter(t -> t.getStatus() != TicketStatus.CANCELLED).count();
        long done = tickets.stream().filter(t -> t.getStatus() == TicketStatus.COMPLETED).count();
        return total == 0 ? 0 : (int) (done * 100 / total);
    }
}