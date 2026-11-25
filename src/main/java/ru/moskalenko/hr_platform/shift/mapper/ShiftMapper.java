package ru.moskalenko.hr_platform.shift.mapper;

import org.springframework.stereotype.Component;
import ru.moskalenko.hr_platform.shift.dto.request.CreateShiftRequest;
import ru.moskalenko.hr_platform.shift.dto.request.CreateTicketRequest;
import ru.moskalenko.hr_platform.shift.dto.response.ShiftCreateResponse;
import ru.moskalenko.hr_platform.shift.dto.response.TicketCreateResponse;
import ru.moskalenko.hr_platform.shift.dto.response.TicketShortResponse;
import ru.moskalenko.hr_platform.shift.entity.Shift;
import ru.moskalenko.hr_platform.shift.entity.Ticket;
import ru.moskalenko.hr_platform.user.dto.UserShortResponse;
import ru.moskalenko.hr_platform.user.entity.User;

import java.util.List;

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
}
