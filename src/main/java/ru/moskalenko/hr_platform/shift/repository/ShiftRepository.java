package ru.moskalenko.hr_platform.shift.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.moskalenko.hr_platform.shift.entity.Shift;

import java.util.Optional;

public interface ShiftRepository extends JpaRepository<Shift, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Shift s where s.id = :id")
    Optional<Shift> findByIdForUpdate(@Param("id") Integer id);
}

