package ru.moskalenko.hr_platform.booking.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.moskalenko.hr_platform.booking.entity.ShiftBooking;
import ru.moskalenko.hr_platform.booking.enums.BookingStatus;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

public interface ShiftBookingRepository extends JpaRepository<ShiftBooking, Integer> {

    // Активные брони смены вместе с пользователями одним запросом (join fetch)
    @Query("""
            select b from ShiftBooking b join fetch b.user
            where b.shiftId = :shiftId and b.status in :statuses
            order by b.bookedAt
            """)
    List<ShiftBooking> findActiveByShiftId(@Param("shiftId") Integer shiftId,
                                           @Param("statuses") Collection<BookingStatus> statuses);

    // Сколько активных броней пользователя пересекаются по времени с заданным промежутком
    @Query("""
            select count(b) from ShiftBooking b join Shift s on s.id = b.shiftId
            where b.user.id = :userId
              and b.status in :statuses
              and s.startDatetime < :shiftEnd
              and s.endDatetime > :shiftStart
            """)
    long countOverlapping(@Param("userId") Integer userId,
                          @Param("shiftStart") Instant shiftStart,
                          @Param("shiftEnd") Instant shiftEnd,
                          @Param("statuses") Collection<BookingStatus> statuses);

    boolean existsByUserIdAndShiftIdAndStatusIn(Integer userId, Integer shiftId, Collection<BookingStatus> statuses);

    long countByShiftIdAndStatusIn(Integer shiftId, Collection<BookingStatus> statuses);
}