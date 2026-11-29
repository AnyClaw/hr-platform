package ru.moskalenko.hr_platform.shift.mapper;

import org.springframework.stereotype.Component;
import ru.moskalenko.hr_platform.booking.entity.ShiftBooking;
import ru.moskalenko.hr_platform.shift.dto.request.CreateShiftRequest;
import ru.moskalenko.hr_platform.shift.dto.request.CreateTicketRequest;
import ru.moskalenko.hr_platform.shift.dto.response.*;
import ru.moskalenko.hr_platform.shift.entity.Shift;
import ru.moskalenko.hr_platform.shift.entity.Ticket;
import ru.moskalenko.hr_platform.shift.enums.ShiftStatus;
import ru.moskalenko.hr_platform.shift.enums.TicketStatus;
import ru.moskalenko.hr_platform.user.dto.UserShortResponse;
import ru.moskalenko.hr_platform.user.entity.User;

import java.util.List;
import java.util.Map;

@Component
public class ShiftMapper {

    public Shift toEntity(CreateShiftRequest request, User creator) {
        Shift shift = new Shift();
        shift.setTitle(request.title());
        shift.setDescription(request.description());
        shift.setStartDatetime(request.startDatetime());
        shift.setEndDatetime(request.endDatetime());
        shift.setRequiredPeople(request.requiredPeople());
        shift.setCreatedBy(creator);
        return shift;
    }

    public Ticket toTicketEntity(CreateTicketRequest request, Integer shiftId) {
        Ticket ticket = new Ticket();
        ticket.setTitle(request.title());
        ticket.setDescription(request.description());
        ticket.setShiftId(shiftId);
        return ticket;
    }

    public ShiftCreateResponse toCreateResponse(Shift shift, List<Ticket> tickets) {
        User creator = shift.getCreatedBy();
        return new ShiftCreateResponse(
                shift.getId(), shift.getTitle(), shift.getDescription(),
                shift.getStartDatetime(), shift.getEndDatetime(), shift.getRequiredPeople(),
                shift.getStatus(), shift.getCreatedAt(),
                new UserShortResponse(creator.getId(), creator.getFirstName(), creator.getLastName()),
                tickets.stream()
                        .map(t -> new TicketShortResponse(t.getId(), t.getTitle(), t.getDescription(), t.getStatus()))
                        .toList(),
                0,
                shift.getRequiredPeople()
        );
    }
    public TicketCreateResponse toTicketCreateResponse(Ticket ticket) {
        return new TicketCreateResponse(
                ticket.getId(), ticket.getTitle(), ticket.getDescription(),
                ticket.getStatus(), ticket.getShiftId(), ticket.getCreatedAt()
        );
    }

    public ShiftStatus resolveStatus(Shift shift, int availableSlots) {
        if (shift.getStatus() == ShiftStatus.AVAILABLE && availableSlots == 0) {
            return ShiftStatus.FILLED;
        }
        return shift.getStatus();
    }

    public ShiftDetailResponse toDetailResponse(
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

    private int progressPercent(List<Ticket> tickets) {
        long total = tickets.stream().filter(t -> t.getStatus() != TicketStatus.CANCELED).count();
        long done = tickets.stream().filter(t -> t.getStatus() == TicketStatus.COMPLETED).count();
        return total == 0 ? 0 : (int) (done * 100 / total);
    }
}
