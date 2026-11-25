package ru.moskalenko.hr_platform.booking.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.moskalenko.hr_platform.booking.dto.BookingResponse;
import ru.moskalenko.hr_platform.booking.entity.ShiftBooking;
import ru.moskalenko.hr_platform.booking.enums.BookingStatus;
import ru.moskalenko.hr_platform.booking.mapper.BookingMapper;
import ru.moskalenko.hr_platform.booking.repository.ShiftBookingRepository;
import ru.moskalenko.hr_platform.shared.exception.BusinessException;
import ru.moskalenko.hr_platform.shared.exception.ConflictException;
import ru.moskalenko.hr_platform.shared.exception.NotFoundException;
import ru.moskalenko.hr_platform.shift.entity.Shift;
import ru.moskalenko.hr_platform.shift.enums.ShiftStatus;
import ru.moskalenko.hr_platform.shift.repository.ShiftRepository;

import org.springframework.transaction.annotation.Transactional;
import ru.moskalenko.hr_platform.user.entity.User;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final ShiftRepository shiftRepository;
    private final ShiftBookingRepository shiftBookingRepository;
    private final BookingMapper bookingMapper;

    @Transactional
    public BookingResponse book(Integer shiftId, User currentUser) {
        Shift shift = shiftRepository.findByIdForUpdate(shiftId)
                .orElseThrow(() -> new NotFoundException("Смена с id " + shiftId + " не найдена"));

        if (shiftBookingRepository.existsByUserIdAndShiftIdAndStatusIn(
                currentUser.getId(), shiftId, BookingStatus.ACTIVE)) {
            throw new ConflictException("Вы уже забронировали эту смену");
        }
        if (shift.getStatus() != ShiftStatus.AVAILABLE) {
            throw new BusinessException("Смена недоступна для бронирования");
        }
        if (shiftBookingRepository.countByShiftIdAndStatusIn(shiftId, BookingStatus.ACTIVE)
                >= shift.getRequiredPeople()) {
            throw new BusinessException("На смене нет свободных мест");
        }
        if (shiftBookingRepository.countOverlapping(
                currentUser.getId(), shift.getStartDatetime(), shift.getEndDatetime(),
                BookingStatus.ACTIVE) > 0) {
            throw new BusinessException("Смена пересекается по времени с другой вашей бронью");
        }

        ShiftBooking booking = new ShiftBooking();
        booking.setUser(currentUser);
        booking.setShiftId(shiftId);

        return bookingMapper.toBookingResponse(shiftBookingRepository.save(booking));
    }
}
