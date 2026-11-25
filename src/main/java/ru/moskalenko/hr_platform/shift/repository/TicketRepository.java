package ru.moskalenko.hr_platform.shift.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.moskalenko.hr_platform.shift.entity.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {}
