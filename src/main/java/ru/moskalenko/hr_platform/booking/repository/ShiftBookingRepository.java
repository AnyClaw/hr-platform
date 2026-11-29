package ru.moskalenko.hr_platform.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.moskalenko.hr_platform.booking.entity.ShiftBooking;
import ru.moskalenko.hr_platform.shared.enums.BookingStatus;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

public interface ShiftBookingRepository extends JpaRepository<ShiftBooking, Integer> {

    // 1. Получить активные брони на смену
    @Query("""
            select b from ShiftBooking b join fetch b.user
            where b.shift.id = :shiftId and b.status in :statuses
            order by b.bookedAt
            """)
    List<ShiftBooking> findActiveBookingsForShift(@Param("shiftId") Integer shiftId,
                                                  @Param("statuses") Collection<BookingStatus> statuses);

    // 2. Посчитать пересечения по времени
    @Query("""
            select count(b) from ShiftBooking b
            where b.user.id = :userId
              and b.status in :statuses
              and b.shift.startDatetime < :shiftEnd
              and b.shift.endDatetime > :shiftStart
            """)
    long countOverlappingBookings(@Param("userId") Integer userId,
                                  @Param("shiftStart") Instant shiftStart,
                                  @Param("shiftEnd") Instant shiftEnd,
                                  @Param("statuses") Collection<BookingStatus> statuses);

    // 3. Проверить, есть ли уже бронь у пользователя на эту смену
    @Query("""
            select count(b) > 0 from ShiftBooking b
            where b.user.id = :userId
              and b.shift.id = :shiftId
              and b.status in :statuses
            """)
    boolean existsBookingForUserAndShift(@Param("userId") Integer userId,
                                         @Param("shiftId") Integer shiftId,
                                         @Param("statuses") Collection<BookingStatus> statuses);

    // 4. Посчитать количество активных броней на смене
    @Query("""
            select count(b) from ShiftBooking b
            where b.shift.id = :shiftId
              and b.status in :statuses
            """)
    long countActiveBookingsForShift(@Param("shiftId") Integer shiftId,
                                     @Param("statuses") Collection<BookingStatus> statuses);
}