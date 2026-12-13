package ru.moskalenko.hr_platform.shift.specification;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import ru.moskalenko.hr_platform.booking.entity.ShiftBooking;
import ru.moskalenko.hr_platform.shared.enums.BookingStatus;
import ru.moskalenko.hr_platform.shared.enums.ShiftStatus;
import ru.moskalenko.hr_platform.shift.entity.Shift;
import ru.moskalenko.hr_platform.user.entity.User;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ShiftSpecification {

    public static Specification<Shift> createdBy(User manager) {
        return (root, query, cb) ->
                manager == null ? cb.conjunction() : cb.equal(root.get("createdBy"), manager);
    }

    public static Specification<Shift> hasStatus(ShiftStatus status) {
        return (root, query, cb) ->
                status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    public static Specification<Shift> statusIn(Collection<ShiftStatus> statuses) {
        return (root, query, cb) ->
                (statuses == null || statuses.isEmpty()) ? cb.conjunction() : root.get("status").in(statuses);
    }

    /** Поиск по названию и описанию, регистронезависимый. */
    public static Specification<Shift> search(String text) {
        return (root, query, cb) -> {
            if (text == null || text.isBlank()) {
                return cb.conjunction();
            }
            String pattern = "%" + escapeLike(text.trim().toLowerCase()) + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern, '\\'),
                    cb.like(cb.lower(cb.coalesce(root.get("description"), "")), pattern, '\\')
            );
        };
    }

    /** Смена ещё не закончилась на момент {@code from}. */
    public static Specification<Shift> endsAfter(Instant from) {
        return (root, query, cb) ->
                from == null ? cb.conjunction() : cb.greaterThanOrEqualTo(root.get("endDatetime"), from);
    }

    /** Смена началась не позже {@code to}. Вместе с endsAfter даёт пересечение интервалов. */
    public static Specification<Shift> startsBefore(Instant to) {
        return (root, query, cb) ->
                to == null ? cb.conjunction() : cb.lessThanOrEqualTo(root.get("startDatetime"), to);
    }

    public static Specification<Shift> isUpcoming(Boolean upcoming) {
        return (root, query, cb) ->
                Boolean.TRUE.equals(upcoming)
                        ? cb.greaterThan(root.get("startDatetime"), Instant.now())
                        : cb.conjunction();
    }

    /** Есть хотя бы одно свободное место. Обезличенный фильтр. */
    public static Specification<Shift> hasFreeSlots() {
        return (root, query, cb) -> cb.greaterThan(root.get("requiredPeople"), activeBookingsCount(root, query, cb));
    }

    /**
     * Персональный фильтр: смену можно забронировать прямо сейчас.
     * Правила совпадают с BookingService.book(), кроме проверки роли — она на уровне эндпоинта.
     */
    public static Specification<Shift> bookableBy(User user) {
        return (root, query, cb) -> {
            if (user == null) {
                return cb.disjunction();
            }
            Instant now = Instant.now();

            Subquery<Integer> overlapping = query.subquery(Integer.class);
            Root<ShiftBooking> ob = overlapping.from(ShiftBooking.class);
            overlapping.select(cb.literal(1))
                    .where(
                            cb.equal(ob.get("user").get("id"), user.getId()),
                            ob.get("status").in(BookingStatus.ACTIVE),
                            cb.lessThan(ob.get("shift").get("startDatetime"), root.get("endDatetime")),
                            cb.greaterThan(ob.get("shift").get("endDatetime"), root.get("startDatetime"))
                    );

            Subquery<Integer> alreadyBooked = query.subquery(Integer.class);
            Root<ShiftBooking> ab = alreadyBooked.from(ShiftBooking.class);
            alreadyBooked.select(cb.literal(1))
                    .where(
                            cb.equal(ab.get("user").get("id"), user.getId()),
                            cb.equal(ab.get("shift").get("id"), root.get("id")),
                            ab.get("status").in(BookingStatus.ACTIVE)
                    );

            return cb.and(
                    cb.equal(root.get("status"), ShiftStatus.AVAILABLE),
                    cb.greaterThan(root.get("startDatetime"), now),
                    cb.greaterThan(root.get("requiredPeople"), activeBookingsCount(root, query, cb)),
                    cb.not(cb.exists(overlapping)),
                    cb.not(cb.exists(alreadyBooked)),
                    cb.or(cb.isNull(root.get("createdBy")),
                            cb.notEqual(root.get("createdBy").get("id"), user.getId()))
            );
        };
    }

    /** Список публичных смен: завершённые и отменённые не показываем. */
    public static Specification<Shift> publicListing(
            String search, ShiftStatus status, Instant from, Instant to,
            Boolean onlyAvailable, Boolean onlyEligible, User currentUser
    ) {
        Specification<Shift> spec = Specification.where(
                        statusIn(List.of(ShiftStatus.AVAILABLE, ShiftStatus.IN_WORK))
                )
                .and(search(search))
                .and(hasStatus(status))
                .and(endsAfter(from))
                .and(startsBefore(to));

        if (Boolean.TRUE.equals(onlyAvailable)) {
            spec = spec.and(hasFreeSlots());
        }
        if (Boolean.TRUE.equals(onlyEligible)) {
            spec = spec.and(bookableBy(currentUser));
        }
        return spec;
    }

    /** Фильтр «мои смены как начальника». */
    public static Specification<Shift> managerListing(
            User manager, String search, ShiftStatus status,
            Instant from, Instant to, Boolean upcoming
    ) {
        return Specification.where(createdBy(manager))
                .and(search(search))
                .and(hasStatus(status))
                .and(endsAfter(from))
                .and(startsBefore(to))
                .and(isUpcoming(upcoming));
    }

    private static Subquery<Long> activeBookingsCount(
            Root<Shift> root, jakarta.persistence.criteria.CommonAbstractCriteria query,
            jakarta.persistence.criteria.CriteriaBuilder cb
    ) {
        Subquery<Long> sub = query.subquery(Long.class);
        Root<ShiftBooking> b = sub.from(ShiftBooking.class);
        sub.select(cb.count(b))
                .where(
                        cb.equal(b.get("shift").get("id"), root.get("id")),
                        b.get("status").in(BookingStatus.ACTIVE)
                );
        return sub;
    }

    private static String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}