package si.sporthub.facilities.services;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.sporthub.facilities.model.OpeningHours;
import si.sporthub.facilities.model.Space;
import si.sporthub.facilities.persistence.FacilityRepository;
import si.sporthub.facilities.persistence.SpaceRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

@ApplicationScoped
public class SpaceService {

    @Inject
    SpaceRepository repository;

    @Inject
    FacilityRepository facilityRepository;

    public Space createSpace(Long facilityId, Space space) {
        validateFacility(facilityId);
        Space created = new Space(
                null,
                facilityId,
                space.name(),
                space.sport(),
                space.indoor(),
                space.capacity(),
                space.price(),
                space.openingHours(),
                space.slotDuration()
        );
        validateSpace(created);
        return repository.create(created);
    }

    public Optional<Space> getSpace(Long spaceId) {

        return repository.findById(spaceId);
    }

    public List<Space> getSpacesByFacility(Long facilityId) {
        validateFacility(facilityId);
        return repository.findByFacilityId(facilityId);
    }

    public List<Space> getSpaces(String sport, Boolean indoor, Integer limit, Integer offset) {
        if (limit != null && limit <= 0) {
            throw new IllegalArgumentException("Invalid limit");
        }
        if (offset != null && offset < 0) {
            throw new IllegalArgumentException("Invalid offset");
        }

        return repository.findAll().stream()
                .filter(space -> sport == null || sport.equalsIgnoreCase(space.sport()))
                .filter(space -> indoor == null || indoor.equals(space.indoor()))
                .skip(offset == null ? 0 : offset)
                .limit(limit == null ? Long.MAX_VALUE : limit)
                .toList();
    }

    public Optional<Space> updateSpace(Long spaceId,Space changes){
        Optional<Space> result = repository.findById(spaceId);
        if (result.isEmpty()) {
            return Optional.empty();
        }
        Space existing = result.get();
        Space space = new Space(
                existing.id(),
                existing.facilityId(),
                changes.name() != null ? changes.name() : existing.name(),
                changes.sport() != null ? changes.sport() : existing.sport(),
                changes.indoor() != null ? changes.indoor() : existing.indoor(),
                changes.capacity() != null ? changes.capacity() : existing.capacity(),
                changes.price() != null ? changes.price() : existing.price(),
                changes.openingHours() != null ? changes.openingHours() : existing.openingHours(),
                changes.slotDuration() != null ? changes.slotDuration() : existing.slotDuration()
        );

        validateSpace(space);
        repository.update(space);
        return Optional.of(space);
    }


    public boolean deleteSpace(Long spaceId) {
        return repository.delete(spaceId);
    }

    private void validateFacility(Long facilityId) {
        if (facilityRepository.findById(facilityId).isEmpty()) {
            throw new NoSuchElementException("Facilitiy not found");
        }
    }

    private void validateSpace(Space space) {
        if (space.name() == null || space.name().isBlank()) {
            throw new IllegalArgumentException("Space name is required");
        }
        if (space.sport() == null || space.sport().isBlank()) {
            throw new IllegalArgumentException("Sport is required");
        }
        if (space.capacity() == null || space.capacity() <= 0) {
            throw new IllegalArgumentException("Invalid capacity");
        }
        if (space.price() == null || space.price().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid price");
        }
        if (space.slotDuration() == null || space.slotDuration() <= 0) {
            throw new IllegalArgumentException("Invalid slot duration");
        }
        validateOpeningHours(space.openingHours());
    }

    private void validateOpeningHours(Set<OpeningHours> openingHours) {
        if (openingHours == null || openingHours.isEmpty()) {
            throw new IllegalArgumentException("Opening hours are required");
        }
        for (OpeningHours hours : openingHours) {
            if (hours == null || hours.day() == null || hours.openingTime() == null || hours.closingTime() == null) {
                throw new IllegalArgumentException("Incomplete opening hours");
            }
            if (!hours.openingTime().isBefore(hours.closingTime())) {
                throw new IllegalArgumentException("Invalid opening hours");
            }
        }
        List<OpeningHours> hours = List.copyOf(openingHours);

        for (int i = 0; i < hours.size(); i++) {
            for (int j = i + 1; j < hours.size(); j++) {
                OpeningHours first = hours.get(i);
                OpeningHours second = hours.get(j);
                if (first.day().equals(second.day())
                        && first.openingTime().isBefore(second.closingTime())
                        && second.openingTime().isBefore(first.closingTime())) {
                    throw new IllegalArgumentException("Overlapping opening hours");
                }
            }
        }
    }
}