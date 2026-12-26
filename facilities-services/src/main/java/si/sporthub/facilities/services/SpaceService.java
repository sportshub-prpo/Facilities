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

    public List<Space> getSpacesByFacility(Long facilityId, String name, String sport, Boolean indoor,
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


    public long countSpaces(String name, String city, String sport, Boolean indoor,
                            BigDecimal minPrice, BigDecimal maxPrice, Integer minCapacity,
                            Integer slotDuration) {
        return filterSpaces(repository.findAll(), name, city, sport, indoor,
                minPrice, maxPrice, minCapacity, slotDuration).size();
    }

    public long countSpacesByFacility(Long facilityId, String name, String sport, Boolean indoor,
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