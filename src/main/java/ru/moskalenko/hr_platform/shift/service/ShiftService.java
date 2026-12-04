package ru.moskalenko.hr_platform.shift.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.moskalenko.hr_platform.booking.entity.ShiftBooking;
import ru.moskalenko.hr_platform.booking.repository.ShiftBookingRepository;
import ru.moskalenko.hr_platform.shared.enums.*;
import ru.moskalenko.hr_platform.shared.exception.BusinessException;
import ru.moskalenko.hr_platform.shared.exception.NotFoundException;
import ru.moskalenko.hr_platform.shift.dto.ShiftResponseDto;
import ru.moskalenko.hr_platform.shift.dto.request.CreateShiftRequest;
import ru.moskalenko.hr_platform.shift.dto.request.CreateTicketRequest;
import ru.moskalenko.hr_platform.shift.dto.response.ShiftCreateResponse;
import ru.moskalenko.hr_platform.shift.dto.response.ShiftDetailResponse;
import ru.moskalenko.hr_platform.shift.dto.response.TicketCreateResponse;
import ru.moskalenko.hr_platform.shift.entity.Shift;
import ru.moskalenko.hr_platform.shift.entity.Ticket;
import ru.moskalenko.hr_platform.shift.mapper.ShiftMapper;
import ru.moskalenko.hr_platform.shift.repository.ShiftRepository;
import ru.moskalenko.hr_platform.shift.repository.TicketRepository;
import ru.moskalenko.hr_platform.shift.repository.UserTicketRepository;
import ru.moskalenko.hr_platform.user.entity.User;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShiftService {

    private final ShiftRepository shiftRepository;
    private final TicketRepository ticketRepository;
    private final ShiftMapper shiftMapper;
    private final UserTicketRepository userTicketRepository;
    private final ShiftBookingRepository shiftBookingRepository;

    @Transactional
    public ShiftCreateResponse create(CreateShiftRequest request, User creator) {
        if (!request.endDatetime().isAfter(request.startDatetime())) {
            throw new BusinessException("Время окончания должно быть позже времени начала");
        }

        Shift shift = shiftMapper.toEntity(request, creator);

        if (request.tickets() != null) {
            List<Ticket> tickets = request.tickets().stream()
                    .map(t -> shiftMapper.toTicketEntity(t, shift))
                    .toList();
            shift.setTickets(tickets);
        }

        Shift savedShift = shiftRepository.save(shift);

        return shiftMapper.toCreateResponse(savedShift);
    }

    @Transactional
    public TicketCreateResponse addTicket(Integer shiftId, CreateTicketRequest request) {
        if (!shiftRepository.existsById(shiftId)) {
            throw new NotFoundException("Смена с id " + shiftId + " не найдена");
        }

        Shift shiftRef = shiftRepository.getReferenceById(shiftId);
        Ticket ticket = ticketRepository.save(shiftMapper.toTicketEntity(request, shiftRef));

        return shiftMapper.toTicketCreateResponse(ticket);
    }

    @Transactional(readOnly = true)
    public ShiftDetailResponse getDetails(Integer shiftId, User currentUser) {
        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new NotFoundException("Смена с id " + shiftId + " не найдена"));

        List<Ticket> tickets = ticketRepository.findByShiftIdOrderById(shiftId);

        // Тут прописаны id заданий и к ним приписано количество людей, которые выполняют это задание?
        Map<Integer, Long> assignedCounts = tickets.isEmpty() ? Map.of() :
                userTicketRepository.countAssigned(
                                tickets.stream().map(Ticket::getId).toList(), UserTicketStatus.CANCELLED)
                        .stream()
                        .collect(Collectors.toMap(
                                UserTicketRepository.TicketAssignmentCount::getTicketId,
                                UserTicketRepository.TicketAssignmentCount::getAssignedCount));

        // Возвращаем брони работников, которые записались на ещё не начавшуюся смену
        List<ShiftBooking> bookings =
                shiftBookingRepository.findActiveBookingsForShift(shiftId, BookingStatus.ACTIVE);

        // Количество работников на смене долступной к записи
        int bookedCount = bookings.size();
        // Количество свободных мест на доступной к записи смене
        int availableSlots = Math.max(0, shift.getRequiredPeople() - bookedCount);
        boolean canBook = canUserBook(shift, currentUser, availableSlots);

        return shiftMapper.toDetailResponse(
                shift, tickets, assignedCounts, bookings, bookedCount, availableSlots, canBook);
    }

    private boolean canUserBook(Shift shift, User user, int availableSlots) {
        if (user == null || user.getRole() != UserRole.STUDENT) {
            return false;
        }
        if (shift.getStatus() != ShiftStatus.AVAILABLE || availableSlots == 0) {
            return false;
        }
        return shiftBookingRepository.countOverlappingBookings(
                user.getId(), shift.getStartDatetime(), shift.getEndDatetime(), BookingStatus.ACTIVE) == 0;
    }

    @Transactional(readOnly = true)
    public Page<ShiftResponseDto> getMyShifts(String search, ShiftStatus status, Instant from, Instant to, Boolean upcoming, int page, int size) {
        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Pageable pageable = Boolean.TRUE.equals(upcoming)
                ? PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "startDatetime"))
                : PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        if (search == null) search = "";

        return shiftRepository.findMyShiftsAsDto(currentUser, search, status, from, to, upcoming, pageable);
    }
}