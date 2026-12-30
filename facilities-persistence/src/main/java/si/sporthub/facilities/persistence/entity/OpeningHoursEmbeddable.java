package si.sporthub.facilities.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Embeddable
public record OpeningHoursEmbeddable(
        @Enumerated(EnumType.STRING)
        @Column(name = "day_of_week", nullable = false)
        DayOfWeek day,
        @Column(name = "opening_time", nullable = false)
        LocalTime openingTime,
        @Column(name = "closing_time", nullable = false)
        LocalTime closingTime
) {}
