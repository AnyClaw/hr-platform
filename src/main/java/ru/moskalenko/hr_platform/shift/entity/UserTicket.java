package ru.moskalenko.hr_platform.shift.entity;

import jakarta.persistence.*;
import lombok.*;
import ru.moskalenko.hr_platform.shared.enums.UserTicketStatus;

import java.time.Instant;

@Entity
@Table(name = "user_tickets")
@Getter
@Setter
@NoArgsConstructor
public class UserTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "ticket_id")
    private Integer ticketId;

    @Enumerated(EnumType.STRING)
    private UserTicketStatus status = UserTicketStatus.IN_WORK;

    private Instant takenAt;
    private Instant completedAt;

    @PrePersist
    void onCreate() {
        takenAt = Instant.now();
    }
}