package si.sporthub.facilities.model;
import java.math.BigDecimal;
import java.util.Set;

public record Space(
     Long id,
     Long facilityId,
     String name,
     String sport,
     Boolean indoor,
     Integer capacity,
     BigDecimal price,
     Set<OpeningHours> openingHours,
     Integer slotDuration) {
}