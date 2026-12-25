package si.sporthub.facilities.services;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.sporthub.facilities.model.OpeningHours;
import si.sporthub.facilities.model.Space;
import si.sporthub.facilities.persistence.FacilityRepository;
import si.sporthub.facilities.persistence.SpaceRepository;
import si.sporthub.facilities.services.exception.BusinessConflictException;
import si.sporthub.facilities.services.exception.InvalidInputException;
import si.sporthub.facilities.services.exception.ResourceNotFoundException;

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

    public Space getSpace(Long spaceId) {
        return repository.findById(spaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Space not found"));
    }

    public List<Space> getSpacesByFacility(Long facilityId) {
        validateFacility(facilityId);
        return repository.findByFacilityId(facilityId);
    }

    public List<Space> getSpaces(String sport, Boolean indoor, Integer limit, Integer offset) {
        if (limit != null && limit <= 0) {
            throw new InvalidInputException("Invalid limit");
        }
        if (offset != null && offset < 0) {
            throw new InvalidInputException("Invalid offset");
        }

        return repository.findAll().stream()
                .filter(space -> sport == null || sport.equalsIgnoreCase(space.sport()))
                .filter(space -> indoor == null || indoor.equals(space.indoor()))
                .skip(offset == null ? 0 : offset)
                .limit(limit == null ? Long.MAX_VALUE : limit)
                .toList();
    }

    public Space updateSpace(Long spaceId,Space changes){
        Space existing = getSpace(spaceId);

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
        if (!repository.update(space)) {
            throw new ResourceNotFoundException("Space not found");
        }
        return space;
    }


    public void deleteSpace(Long spaceId) {

        if (!repository.delete(spaceId)) {
            throw new ResourceNotFoundException("Space not found");
        }
    }

    private void validateFacility(Long facilityId) {
        if (facilityRepository.findById(facilityId).isEmpty()) {
            throw new ResourceNotFoundException("Facility not found");
        }
    }

    private void validateSpace(Space space) {
        if (space.name() == null || space.name().isBlank()) {
            throw new InvalidInputException("Space name is required");
        }
        if (space.sport() == null || space.sport().isBlank()) {
            throw new InvalidInputException("Sport is required");
        }
        if (space.capacity() == null || space.capacity() <= 0) {
            throw new InvalidInputException("Invalid capacity");
        }
        if (space.price() == null || space.price().compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidInputException("Invalid price");
        }
        if (space.slotDuration() == null || space.slotDuration() <= 0) {
            throw new InvalidInputException("Invalid slot duration");
        }
        validateOpeningHours(space.openingHours());
    }

    private void validateOpeningHours(Set<OpeningHours> openingHours) {
        if (openingHours == null || openingHours.isEmpty()) {
            throw new InvalidInputException("Opening hours are required");
        }
        for (OpeningHours hours : openingHours) {
            if (hours == null || hours.day() == null || hours.openingTime() == null || hours.closingTime() == null) {
                throw new InvalidInputException("Incomplete opening hours");
            }
            if (!hours.openingTime().isBefore(hours.closingTime())) {
                throw new InvalidInputException("Invalid opening hours");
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
                    throw new InvalidInputException("Overlapping opening hours");
                }
            }
        }
    }
}