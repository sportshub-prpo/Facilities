package si.sporthub.facilities.model;

import java.util.UUID;

public record Facility(
        UUID id,
        UUID managerId,
        String name,
        String address,
        String city,
        String phoneNumber,
        String email,
        String description
) {}