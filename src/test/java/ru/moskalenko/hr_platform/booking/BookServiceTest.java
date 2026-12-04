package ru.moskalenko.hr_platform.booking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.moskalenko.hr_platform.booking.mapper.BookingMapper;
import ru.moskalenko.hr_platform.booking.repository.ShiftBookingRepository;
import ru.moskalenko.hr_platform.booking.service.BookingService;
import ru.moskalenko.hr_platform.shared.enums.BookingStatus;
import ru.moskalenko.hr_platform.shared.enums.ShiftStatus;
import ru.moskalenko.hr_platform.shared.exception.BusinessException;
import ru.moskalenko.hr_platform.shared.exception.ConflictException;
import ru.moskalenko.hr_platform.shift.entity.Shift;
import ru.moskalenko.hr_platform.shift.repository.ShiftRepository;
import ru.moskalenko.hr_platform.user.entity.User;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    ShiftRepository shiftRepository;
    @Mock
    ShiftBookingRepository shiftBookingRepository;
    @Mock
    BookingMapper bookingMapper;
    @InjectMocks
    BookingService bookingService;

    @Test
    @DisplayName("book: у пользователя уже есть активная бронь на эту смену (ConflictException), save не вызывается")
    void book_throwsConflictException() {
        int shiftId = 1;
        int userId = 0;

        User currentUser = Mockito.mock(User.class);
        Shift shift = Mockito.mock(Shift.class);
        shift.setId(shiftId);
        shift.setStatus(ShiftStatus.AVAILABLE);
        shift.setRequiredPeople(5);

        when(shiftRepository.findByIdForUpdate(shiftId)).thenReturn(Optional.of(shift));
        when(shiftBookingRepository.existsBookingForUserAndShift(userId, shiftId, BookingStatus.ACTIVE)).thenReturn(true);

        assertThrows(ConflictException.class, () -> bookingService.book(shiftId, currentUser));

        verify(shiftBookingRepository, never()).save(any());
        verify(bookingMapper, never()).toBookingResponse(any());
        verify(shiftBookingRepository, never()).countActiveBookingsForShift(any(), any());
        verify(shiftBookingRepository, never()).countOverlappingBookings(any(), any(), any(), any());
    }

    @Test
    void book_throwsBusinessExceptionNoFreeRoles() {
        int shiftId = 1;
        int userId = 0;

        User currentUser = Mockito.mock(User.class);
        Shift shift = Mockito.mock(Shift.class);
        shift.setId(shiftId);
        shift.setStatus(ShiftStatus.FILLED);
        shift.setRequiredPeople(5);

        when(shiftRepository.findByIdForUpdate(shiftId)).thenReturn(Optional.of(shift));
        when(shiftBookingRepository.existsBookingForUserAndShift(userId, shiftId, BookingStatus.ACTIVE)).thenReturn(false);

        assertThrows(BusinessException.class, () -> bookingService.book(shiftId, currentUser));

        verify(shiftBookingRepository, never()).save(any());
        verify(bookingMapper, never()).toBookingResponse(any());
        verify(shiftBookingRepository, never()).countOverlappingBookings(any(), any(), any(), any());
    }

    @Test
    void book_throwsBusinessExceptionOverlappingShift() {
        int shiftId = 1;
        int userId = 0;

        User currentUser = Mockito.mock(User.class);
        Shift shift = Mockito.mock(Shift.class);
        shift.setId(shiftId);
        shift.setStatus(ShiftStatus.FILLED);
        shift.setRequiredPeople(5);

        when(shiftRepository.findByIdForUpdate(shiftId)).thenReturn(Optional.of(shift));
        when(shiftBookingRepository.existsBookingForUserAndShift(userId, shiftId, BookingStatus.ACTIVE)).thenReturn(false);

        assertThrows(BusinessException.class, () -> bookingService.book(shiftId, currentUser));

        verify(shiftBookingRepository, never()).save(any());
        verify(bookingMapper, never()).toBookingResponse(any());
    }
}
