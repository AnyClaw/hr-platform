package ru.moskalenko.hr_platform.booking.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.moskalenko.hr_platform.booking.dto.BookingResponse;
import ru.moskalenko.hr_platform.booking.entity.ShiftBooking;

@Mapper(componentModel = "spring")
public interface BookingMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "shift.id", target = "shiftId")
    @Mapping(target = "message", constant = "Смена успешно забронирована")
    BookingResponse toBookingResponse(ShiftBooking booking);
}