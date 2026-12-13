package ru.moskalenko.hr_platform.shift.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.moskalenko.hr_platform.booking.entity.ShiftBooking;
import ru.moskalenko.hr_platform.booking.repository.ShiftBookingRepository;
import ru.moskalenko.hr_platform.shared.enums.*;
import ru.moskalenko.hr_platform.shared.exception.BusinessException;
import ru.moskalenko.hr_platform.shared.exception.NotFoundException;
import ru.moskalenko.hr_platform.shift.dto.response.*;
import ru.moskalenko.hr_platform.shift.dto.request.CreateShiftRequest;
import ru.moskalenko.hr_platform.shift.dto.request.CreateTicketRequest;
import ru.moskalenko.hr_platform.shift.entity.Shift;
import ru.moskalenko.hr_platform.shift.entity.Ticket;
import ru.moskalenko.hr_platform.shift.mapper.ShiftMapper;
import ru.moskalenko.hr_platform.shift.repository.ShiftRepository;
import ru.moskalenko.hr_platform.shift.repository.TicketRepository;
import ru.moskalenko.hr_platform.shift.repository.UserTicketRepository;
import ru.moskalenko.hr_platform.shift.specification.ShiftSpecification;
import ru.moskalenko.hr_platform.user.dto.UserShortResponse;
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

        Map<Integer, Long> assignedCounts = tickets.isEmpty() ? Map.of() :
                userTicketRepository.countAssigned(
                                tickets.stream().map(Ticket::getId).toList(), UserTicketStatus.CANCELLED)
                        .stream()
                        .collect(Collectors.toMap(
                                UserTicketRepository.TicketAssignmentCount::getTicketId,
                                UserTicketRepository.TicketAssignmentCount::getAssignedCount));

        List<ShiftBooking> bookings =
                shiftBookingRepository.findActiveBookingsForShift(shiftId, BookingStatus.ACTIVE);

        int bookedCount = bookings.size();
        int availableSlots = Math.max(0, shift.getRequiredPeople() - bookedCount);
        boolean canBook = canUserBook(shift, currentUser, availableSlots);

        return shiftMapper.toDetailResponse(
                shift, tickets, assignedCounts, bookings, bookedCount, availableSlots, canBook);
    }

    private boolean canUserBook(Shift shift, User user, int availableSlots) {
        if (user == null || user.getRole() != UserRole.STUDENT) return false;
        if (shift.getStatus() != ShiftStatus.AVAILABLE || availableSlots == 0) return false;
        if (!shift.getStartDatetime().isAfter(Instant.now())) return false;
        if (shift.getCreatedBy() != null && shift.getCreatedBy().getId().equals(user.getId()))
            return false;

        return !shiftBookingRepository.existsBookingForUserAndShift(
                user.getId(), shift.getId(), BookingStatus.ACTIVE
        ) && shiftBookingRepository.countOverlappingBookings(
                user.getId(), shift.getStartDatetime(), shift.getEndDatetime(), BookingStatus.ACTIVE
        ) == 0;
    }

    @Transactional(readOnly = true)
    public Page<ShiftListItemResponse> getShifts(
            String search, ShiftStatus status, Instant from, Instant to,
            Boolean onlyAvailable, Boolean onlyEligible, User currentUser, int page, int size
    ) {
        validatePagination(page, size);
        validatePeriod(from, to);

        if (Boolean.TRUE.equals(onlyEligible) && currentUser.getRole() != UserRole.STUDENT) {
            throw new BusinessException("Фильтр «доступно мне» применим только к студентам");
        }

        Specification<Shift> spec = ShiftSpecification.publicListing(
                search, status, from, to, onlyAvailable, onlyEligible, currentUser);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "startDatetime"));
        Page<Shift> shifts = shiftRepository.findAll(spec, pageable);

        Map<Integer, Long> bookedCounts = loadBookedCounts(shifts.getContent());

        return shifts.map(shift -> toListItem(shift, bookedCounts, currentUser));
    }

    @Transactional(readOnly = true)
    public Page<ShiftListItemResponse> getMyShifts(
            String search, ShiftStatus status, Instant from, Instant to,
            Boolean upcoming, User currentUser, int page, int size
    ) {
        validatePagination(page, size);
        validatePeriod(from, to);

        Specification<Shift> spec = ShiftSpecification.managerListing(
                currentUser, search, status, from, to, upcoming);

        Pageable pageable = Boolean.TRUE.equals(upcoming)
                ? PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "startDatetime"))
                : PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Shift> shifts = shiftRepository.findAll(spec, pageable);
        Map<Integer, Long> bookedCounts = loadBookedCounts(shifts.getContent());

        return shifts.map(shift -> toListItem(shift, bookedCounts, currentUser));
    }

    private Map<Integer, Long> loadBookedCounts(List<Shift> shifts) {
        if (shifts.isEmpty()) {
            return Map.of();
        }
        List<Integer> ids = shifts.stream().map(Shift::getId).toList();
        return shiftRepository.countBookingsByShiftIds(ids, BookingStatus.ACTIVE).stream()
                .collect(Collectors.toMap(
                        ShiftRepository.ShiftBookedCount::getShiftId,
                        ShiftRepository.ShiftBookedCount::getBookedCount));
    }

    private ShiftListItemResponse toListItem(Shift shift, Map<Integer, Long> bookedCounts, User currentUser) {
        int bookedCount = bookedCounts.getOrDefault(shift.getId(), 0L).intValue();
        int availableSlots = Math.max(0, shift.getRequiredPeople() - bookedCount);

        User creator = shift.getCreatedBy();
        UserShortResponse creatorDto = creator == null ? null
                : new UserShortResponse(creator.getId(), creator.getFirstName(), creator.getLastName());

        return new ShiftListItemResponse(
                shift.getId(), shift.getTitle(), shift.getDescription(),
                shift.getStartDatetime(), shift.getEndDatetime(), shift.getRequiredPeople(),
                bookedCount, availableSlots,
                shiftMapper.resolveStatus(shift, availableSlots),
                shift.getCreatedAt(), creatorDto,
                canUserBook(shift, currentUser, availableSlots)
        );
    }

    private void validatePagination(int page, int size) {
        if (page < 0) throw new BusinessException("Номер страницы не может быть отрицательным");
        if (size < 1 || size > 100) throw new BusinessException("Размер страницы должен быть от 1 до 100");
    }

    private void validatePeriod(Instant from, Instant to) {
        if (from != null && to != null && to.isBefore(from)) {
            throw new BusinessException("Конец периода не может быть раньше начала");
        }
    }
}