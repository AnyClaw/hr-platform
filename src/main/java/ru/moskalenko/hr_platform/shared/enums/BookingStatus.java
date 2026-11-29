package ru.moskalenko.hr_platform.shared.enums;

import java.util.EnumSet;
import java.util.Set;

public enum BookingStatus {
    BOOKED, IN_PROGRESS, PENDING_APPROVAL, COMPLETED, CANCELLED, EXCHANGED;

    public static final Set<BookingStatus> ACTIVE =
            EnumSet.of(BOOKED, IN_PROGRESS, PENDING_APPROVAL, COMPLETED);
}
