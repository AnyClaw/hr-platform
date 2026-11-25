package ru.moskalenko.hr_platform.shift.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.moskalenko.hr_platform.shared.exception.BusinessException;
import ru.moskalenko.hr_platform.shared.exception.NotFoundException;
import ru.moskalenko.hr_platform.shift.dto.request.CreateShiftRequest;
import ru.moskalenko.hr_platform.shift.dto.request.CreateTicketRequest;
import ru.moskalenko.hr_platform.shift.dto.response.ShiftCreateResponse;
import ru.moskalenko.hr_platform.shift.dto.response.TicketCreateResponse;
import ru.moskalenko.hr_platform.shift.entity.Shift;
import ru.moskalenko.hr_platform.shift.entity.Ticket;
import ru.moskalenko.hr_platform.shift.mapper.ShiftMapper;
import ru.moskalenko.hr_platform.shift.repository.ShiftRepository;
import ru.moskalenko.hr_platform.shift.repository.TicketRepository;
import ru.moskalenko.hr_platform.user.entity.User;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ShiftService {

    private final ShiftRepository shiftRepository;
    private final TicketRepository ticketRepository;
    private final ShiftMapper shiftMapper;

    @Transactional
    public ShiftCreateResponse create(CreateShiftRequest request, User creator) {
        if (!request.endDatetime().isAfter(request.startDatetime())) {
            throw new BusinessException("Время окончания должно быть позже времени начала");
        }

        Shift shift = shiftRepository.save(shiftMapper.toEntity(request, creator));

        List<Ticket> tickets = request.tickets() == null ? List.of() :
                ticketRepository.saveAll(
                        request.tickets().stream()
                                .map(t -> shiftMapper.toTicketEntity(t, shift.getId()))
                                .toList()
                );

        return shiftMapper.toCreateResponse(shift, tickets);
    }

    @Transactional
    public TicketCreateResponse addTicket(Integer shiftId, CreateTicketRequest request) {
        if (!shiftRepository.existsById(shiftId)) {
            throw new NotFoundException("Смена с id " + shiftId + " не найдена");
        }
        Ticket ticket = ticketRepository.save(shiftMapper.toTicketEntity(request, shiftId));
        return shiftMapper.toTicketCreateResponse(ticket);
    }
}