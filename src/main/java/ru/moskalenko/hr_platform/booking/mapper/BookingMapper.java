package ru.moskalenko.hr_platform.booking.mapper;

import org.springframework.stereotype.Component;
import ru.moskalenko.hr_platform.booking.dto.BookingResponse;
import ru.moskalenko.hr_platform.booking.entity.ShiftBooking;

@Component
public class BookingMapper {

    public BookingResponse toBookingResponse(ShiftBooking booking) {
        return new BookingResponse(
                booking.getId(), booking.getUser().getId(), booking.getShiftId(),
                booking.getBookedAt(), booking.getStatus(), "Смена успешно забронирована"
        );
    }
}