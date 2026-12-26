package si.sporthub.facilities.services;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.sporthub.facilities.model.Facility;
import si.sporthub.facilities.persistence.FacilityRepository;
import si.sporthub.facilities.persistence.SpaceRepository;
import si.sporthub.facilities.services.exception.BusinessConflictException;
import si.sporthub.facilities.services.exception.InvalidInputException;
import si.sporthub.facilities.services.exception.ResourceNotFoundException;

import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class FacilityService {

    @Inject
    FacilityRepository repository;

    @Inject
    SpaceRepository spaceRepository;


    private void validateFacility(Facility facility){

        if (facility.name() == null || facility.name().isBlank() || facility.name().length() > 120) {
            throw new InvalidInputException("Invalid facility name");
        }

        if (facility.address() == null || facility.address().isBlank() || facility.address().length() > 200) {
            throw new InvalidInputException("Invalid facility address");
        }

        if (facility.city() == null || facility.city().isBlank() || facility.city().length() > 100) {
            throw new InvalidInputException("Invalid facility city");
        }

        if (facility.phoneNumber() != null && (facility.phoneNumber().isEmpty() || facility.phoneNumber().length() > 30)) {
            throw new InvalidInputException("Invalid phone number");
        }

        if (facility.email() != null && (facility.email().isBlank() || facility.email().length() > 254)) {
            throw new InvalidInputException("Invalid email");
        }

        if (facility.description() != null && facility.description().length() > 1000) {
            throw new InvalidInputException("Description is too long");
        }

    }

    public Facility createFacility(Facility facility){
        validateFacility(facility);
        return repository.create(facility);
    }

    public List<Facility> getFacilities(String name, String city, String sport, Integer limit, Integer offset){
        if( limit!=null && (limit <= 0 || limit > 100)){
            throw new InvalidInputException("Invalid limit");
        }
        if( offset!=null && offset < 0 ){
            throw new InvalidInputException("Invalid offset");
        }

        return filterFacilities(name, city, sport).stream()
                .skip(offset == null ? 0 : offset)
                .limit(limit == null ? 20 : limit)
                .toList();

    }

    public Facility updateFacility(UUID id, Facility changes) {

        Facility existing = getFacility(id);

        if (changes.name() == null && changes.address() == null
                && changes.city() == null && changes.phoneNumber() == null
                && changes.email() == null && changes.description() == null) {
            throw new InvalidInputException("No changes provided");
        }

        Facility facility = new Facility(
                existing.id(),
                existing.managerId(),
                changes.name() != null ? changes.name() : existing.name(),
                changes.address() != null ? changes.address() : existing.address(),
                changes.city() != null ? changes.city() : existing.city(),
                changes.phoneNumber() != null ? changes.phoneNumber() : existing.phoneNumber(),
                changes.email() != null ? changes.email() : existing.email(),
                changes.description() != null ? changes.description() : existing.description()
        );

        validateFacility(facility);

        if (!repository.update(facility)) {
            throw new ResourceNotFoundException("Facility not found");
        }

        return facility;
    }

    public void deleteFacility(UUID id){
        getFacility(id);
        if (!spaceRepository.findByFacilityId(id).isEmpty()) {
            throw new BusinessConflictException("Facility contains existing spaces");
        }
        if (!repository.delete(id)) {
            throw new ResourceNotFoundException("Facility not found");
        }
    }

    public Facility getFacility(UUID id) {
        return  repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facility not found"));
    }


    public long countFacilities(String name, String city, String sport) {
        return filterFacilities(name, city, sport).size();
    }

    private List<Facility> filterFacilities(String name, String city, String sport) {
        if (name != null && (name.isEmpty() || name.length() > 120)) {
            throw new InvalidInputException("Invalid name filter");
        }
        if (city != null && (city.isEmpty() || city.length() > 100)) {
            throw new InvalidInputException("Invalid city filter");
        }
        if (sport != null && (sport.length() > 50 || !sport.matches("^[A-Z][A-Z0-9_]*$"))) {
            throw new InvalidInputException("Invalid sport filter");
        }

        return repository.findAll().stream()
                .filter(facility -> name == null || facility.name().toLowerCase().contains(name.toLowerCase()))
                .filter(facility -> city == null || facility.city().equalsIgnoreCase(city))
                .filter(facility -> sport == null || spaceRepository.findByFacilityId(facility.id()).stream()
                        .anyMatch(space -> sport.equalsIgnoreCase(space.sport())))
                .toList();
    }

}