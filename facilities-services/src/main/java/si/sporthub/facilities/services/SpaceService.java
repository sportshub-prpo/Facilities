package si.sporthub.facilities.services;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.sporthub.facilities.model.OpeningHours;
import si.sporthub.facilities.model.Space;
import si.sporthub.facilities.persistence.FacilityRepository;
import si.sporthub.facilities.persistence.SpaceRepository;

import si.sporthub.facilities.services.exception.InvalidInputException;
import si.sporthub.facilities.services.exception.ResourceNotFoundException;


import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import java.util.UUID;
import java.util.HashSet;
import java.time.DayOfWeek;

@ApplicationScoped
public class SpaceService {

    @Inject
    SpaceRepository repository;

    @Inject
    FacilityRepository facilityRepository;

    public Space createSpace(UUID facilityId, Space space) {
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
                space.slotDuration(),
                space.description()
        );
        validateSpace(created);
        return repository.create(created);
    }


    public Space getSpace(UUID spaceId) {
        return repository.findById(spaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Space not found"));
    }

    public List<Space> getSpacesByFacility(UUID facilityId, String name, String sport, Boolean indoor,
                                           BigDecimal minPrice, BigDecimal maxPrice, Integer minCapacity,
                                           Integer slotDuration, String sortBy, String order,
                                           Integer limit, Integer offset) {
        validateFacility(facilityId);
        validatePagination(limit, offset);
        List<Space> spaces = filterSpaces(repository.findByFacilityId(facilityId), name, null, sport, indoor,
                minPrice, maxPrice, minCapacity, slotDuration);


        return  spaces.stream()
                .sorted(getComparator(sortBy, order))
                .skip(offset == null ? 0 : offset)
                .limit(limit == null ? 20 : limit)
                .toList();
    }

    public List<Space> getSpaces(String name, String city, String sport, Boolean indoor,
                                 BigDecimal minPrice, BigDecimal maxPrice, Integer minCapacity,
                                 Integer slotDuration, String sortBy, String order,
                                 Integer limit, Integer offset) {

        validatePagination(limit, offset);
        List<Space> spaces = filterSpaces(repository.findAll(), name, city, sport, indoor,
                minPrice, maxPrice, minCapacity, slotDuration);

        return  spaces.stream()
                .sorted(getComparator(sortBy, order))
                .skip(offset == null ? 0 : offset)
                .limit(limit == null ? 20 : limit)
                .toList();
    }


    public Space updateSpace(UUID spaceId,Space changes){
        Space existing = getSpace(spaceId);

        if (changes.name() == null && changes.sport() == null
                && changes.indoor() == null && changes.capacity() == null
                && changes.price() == null && changes.openingHours() == null
                && changes.slotDuration() == null && changes.description() == null) {
            throw new InvalidInputException("No changes provided");
        }

        Space space = new Space(
                existing.id(),
                existing.facilityId(),
                changes.name() != null ? changes.name() : existing.name(),
                changes.sport() != null ? changes.sport() : existing.sport(),
                changes.indoor() != null ? changes.indoor() : existing.indoor(),
                changes.capacity() != null ? changes.capacity() : existing.capacity(),
                changes.price() != null ? changes.price() : existing.price(),
                changes.openingHours() != null ? changes.openingHours() : existing.openingHours(),
                changes.slotDuration() != null ? changes.slotDuration() : existing.slotDuration(),
                changes.description() != null ? changes.description() : existing.description()

        );

        validateSpace(space);
        if (!repository.update(space)) {
            throw new ResourceNotFoundException("Space not found");
        }
        return space;
    }


    public void deleteSpace(UUID spaceId) {

        if (!repository.delete(spaceId)) {
            throw new ResourceNotFoundException("Space not found");
        }
    }




    private void validateFacility(UUID facilityId) {
        if (facilityRepository.findById(facilityId).isEmpty()) {
            throw new ResourceNotFoundException("Facility not found");
        }
    }

    private void validateSpace(Space space) {
        if (space.name() == null || space.name().isBlank() || space.name().length() > 120) {
            throw new InvalidInputException("Invalid space name");
        }
        if (space.sport() == null || space.sport().length() > 50
                || !space.sport().matches("^[A-Z][A-Z0-9_]*$")) {
            throw new InvalidInputException("Invalid sport");
        }
        if (space.indoor() == null) {
            throw new InvalidInputException("Indoor is required");
        }
        if (space.capacity() == null || space.capacity() <= 0) {
            throw new InvalidInputException("Invalid capacity");
        }
        if (space.price() == null || space.price().signum() < 0
                || space.price().stripTrailingZeros().scale() > 2) {
            throw new InvalidInputException("Invalid price");
        }
        if (space.slotDuration() == null || space.slotDuration() <= 0
                || space.slotDuration() > 1440) {
            throw new InvalidInputException("Invalid slot duration");
        }
        if (space.description() != null && space.description().length() > 1000) {
            throw new InvalidInputException("Description is too long");
        }
        validateOpeningHours(space.openingHours());
    }

    private void validateOpeningHours(Set<OpeningHours> openingHours) {

        if (openingHours == null || openingHours.size() > 7) {
            throw new InvalidInputException("Invalid opening hours");
        }

        Set<DayOfWeek> days = new HashSet<>();

        for (OpeningHours hours : openingHours) {
            if (hours == null || hours.day() == null
                    || hours.openingTime() == null || hours.closingTime() == null) {
                throw new InvalidInputException("Incomplete opening hours");
            }
            if (!hours.openingTime().isBefore(hours.closingTime())) {
                throw new InvalidInputException("Invalid opening hours");
            }
            if (!days.add(hours.day())) {
                throw new InvalidInputException("Only one opening interval per day is allowed");
            }
        }
    }


    public long countSpaces(String name, String city, String sport, Boolean indoor,
                            BigDecimal minPrice, BigDecimal maxPrice, Integer minCapacity,
                            Integer slotDuration) {
        return filterSpaces(repository.findAll(), name, city, sport, indoor,
                minPrice, maxPrice, minCapacity, slotDuration).size();
    }

    public long countSpacesByFacility(UUID facilityId, String name, String sport, Boolean indoor,
                                      BigDecimal minPrice, BigDecimal maxPrice, Integer minCapacity,
                                      Integer slotDuration) {
        validateFacility(facilityId);
        return filterSpaces(repository.findByFacilityId(facilityId), name, null, sport, indoor,
                minPrice, maxPrice, minCapacity, slotDuration).size();
    }


    private List<Space> filterSpaces(List<Space> spaces, String name, String city, String sport,
                                     Boolean indoor, BigDecimal minPrice, BigDecimal maxPrice,
                                     Integer minCapacity, Integer slotDuration) {

        validateFilters(minPrice, maxPrice, minCapacity, slotDuration);

        if (name != null && (name.isEmpty() || name.length() > 120)) {
            throw new InvalidInputException("Invalid name filter");
        }
        if (city != null && (city.isEmpty() || city.length() > 100)) {
            throw new InvalidInputException("Invalid city filter");
        }
        if (sport != null && (sport.length() > 50 || !sport.matches("^[A-Z][A-Z0-9_]*$"))) {
            throw new InvalidInputException("Invalid sport filter");
        }

        return spaces.stream()
                .filter(space -> name == null || space.name().toLowerCase().contains(name.toLowerCase()))
                .filter(space -> city == null || facilityRepository.findById(space.facilityId())
                        .map(facility -> city.equalsIgnoreCase(facility.city()))
                        .orElse(false))
                .filter(space -> sport == null || sport.equalsIgnoreCase(space.sport()))
                .filter(space -> indoor == null || indoor.equals(space.indoor()))
                .filter(space -> minPrice == null || space.price().compareTo(minPrice) >= 0)
                .filter(space -> maxPrice == null || space.price().compareTo(maxPrice) <= 0)
                .filter(space -> minCapacity == null || space.capacity() >= minCapacity)
                .filter(space -> slotDuration == null || slotDuration.equals(space.slotDuration()))
                .toList();
    }

    private void validateFilters(BigDecimal minPrice, BigDecimal maxPrice,
                                 Integer minCapacity, Integer slotDuration) {
        if (minPrice != null && (minPrice.signum() < 0 || minPrice.stripTrailingZeros().scale() > 2)) {
            throw new InvalidInputException("Invalid minimum price");
        }
        if (maxPrice != null && (maxPrice.signum() < 0 || maxPrice.stripTrailingZeros().scale() > 2)) {
            throw new InvalidInputException("Invalid maximum price");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new InvalidInputException("Minimum price cannot exceed maximum price");
        }
        if (minCapacity != null && minCapacity <= 0) {
            throw new InvalidInputException("Invalid minimum capacity");
        }
        if (slotDuration != null && (slotDuration <= 0 || slotDuration > 1440)) {
            throw new InvalidInputException("Invalid slot duration");
        }

    }

    private void validatePagination(Integer limit, Integer offset) {
        if (limit != null && (limit <= 0 || limit > 100)) {
            throw new InvalidInputException("Invalid limit");
        }
        if (offset != null && offset < 0) {
            throw new InvalidInputException("Invalid offset");
        }
    }

    private Comparator<Space> getComparator(String sortBy, String order) {
        Comparator<Space> comparator = Comparator.comparing(Space::name);

        if ("price".equals(sortBy)) {
            comparator = Comparator.comparing(Space::price);
        } else if ("capacity".equals(sortBy)) {
            comparator = Comparator.comparing(Space::capacity);
        } else if (sortBy != null && !"name".equals(sortBy)) {
            throw new InvalidInputException("Invalid sort field");
        }
        if ("DESC".equals(order)) {
            comparator = comparator.reversed();
        } else if (order != null && !"ASC".equals(order)) {
            throw new InvalidInputException("Invalid sort order");
        }

        return comparator.thenComparing(Space::id);
    }


}