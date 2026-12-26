package si.sporthub.facilities.model;

import java.util.UUID;
import java.math.BigDecimal;
import java.util.Set;

public record Space(
        UUID id,
        UUID facilityId,
        String name,
        String sport,
        Boolean indoor,
        Integer capacity,
        BigDecimal price,
        Set<OpeningHours> openingHours,
        Integer slotDuration,
        String description
) {}