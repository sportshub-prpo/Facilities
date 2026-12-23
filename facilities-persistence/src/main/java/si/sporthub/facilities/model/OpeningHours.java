package si.sporthub.facilities.model;
import java.time.DayOfWeek;
import java.time.LocalTime;
public record OpeningHours(DayOfWeek day, LocalTime openingTime, LocalTime closingTime
) {

}