package ru.moskalenko.hr_platform.shift.entity;

import jakarta.persistence.*;
import lombok.*;
import ru.moskalenko.hr_platform.shift.enums.ShiftStatus;
import ru.moskalenko.hr_platform.user.entity.User;

import java.time.Instant;

@Entity
@Table(name = "shifts")
@Getter
@Setter
@NoArgsConstructor
public class Shift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Instant startDatetime;
    private Instant endDatetime;
    private Integer requiredPeople;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    // Значение задаём в Java: Hibernate вставляет null явно, и default из БД не сработает
    @Enumerated(EnumType.STRING)
    private ShiftStatus status = ShiftStatus.AVAILABLE;

    private Instant createdAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }
}