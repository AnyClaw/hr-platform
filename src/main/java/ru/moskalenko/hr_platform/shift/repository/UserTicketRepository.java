package ru.moskalenko.hr_platform.shift.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.moskalenko.hr_platform.shift.entity.UserTicket;
import ru.moskalenko.hr_platform.shared.enums.UserTicketStatus;

import java.util.Collection;
import java.util.List;

public interface UserTicketRepository extends JpaRepository<UserTicket, Integer> {

    @Query("""
            select ut.ticketId as ticketId, count(ut) as assignedCount
            from UserTicket ut
            where ut.ticketId in :ticketIds and ut.status <> :excluded
            group by ut.ticketId
            """)
    List<TicketAssignmentCount> countAssigned(@Param("ticketIds") Collection<Integer> ticketIds,
                                              @Param("excluded") UserTicketStatus excluded);

    interface TicketAssignmentCount {
        Integer getTicketId();
        Long getAssignedCount();
    }
}
