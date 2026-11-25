package ru.moskalenko.hr_platform.booking.entity;

import ru.moskalenko.hr_platform.booking.enums.BookingStatus;
import jakarta.persistence.*;
import lombok.*;
import ru.moskalenko.hr_platform.user.entity.User;

import java.time.Instant;
@Entity
@Table(name = "shift_bookings")
@Getter
@Setter
@NoArgsConstructor
public class ShiftBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "shift_id")
    private Integer shiftId;

    private Instant bookedAt;
    private Instant startedAt;
    private Instant finishedAt;

    @Enumerated(EnumType.STRING)
    private BookingStatus status = BookingStatus.BOOKED;

    @Column(columnDefinition = "TEXT")
    private String cancellationReason;

    @PrePersist
    void onCreate() {
        bookedAt = Instant.now();
    }
}
