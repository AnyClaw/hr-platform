package ru.moskalenko.hr_platform.shift.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.moskalenko.hr_platform.shift.entity.Ticket;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {

    List<Ticket> findByShiftIdOrderById(Integer shiftId);

}
