package ru.moskalenko.hr_platform.shift.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import ru.moskalenko.hr_platform.shared.enums.BookingStatus;
import ru.moskalenko.hr_platform.shift.entity.Shift;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ShiftRepository extends JpaRepository<Shift, Integer>, JpaSpecificationExecutor<Shift> {

    @Override
    @EntityGraph(attributePaths = {"createdBy"})
    Page<Shift> findAll(Specification<Shift> spec, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Shift s where s.id = :id")
    Optional<Shift> findByIdForUpdate(@Param("id") Integer id);

    @Query("""
            select b.shift.id as shiftId, count(b) as bookedCount
            from ShiftBooking b
            where b.shift.id in :shiftIds and b.status in :statuses
            group by b.shift.id
            """)
    List<ShiftBookedCount> countBookingsByShiftIds(
            @Param("shiftIds") Collection<Integer> shiftIds,
            @Param("statuses") Collection<BookingStatus> statuses
    );

    interface ShiftBookedCount {
        Integer getShiftId();
        Long getBookedCount();
    }
}
