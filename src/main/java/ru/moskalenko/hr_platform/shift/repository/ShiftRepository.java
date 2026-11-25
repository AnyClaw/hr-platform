package ru.moskalenko.hr_platform.shift.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.moskalenko.hr_platform.shift.entity.Shift;

public interface ShiftRepository extends JpaRepository<Shift, Integer> {}

