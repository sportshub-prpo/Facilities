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

@ApplicationScoped
public class FacilityService {

    @Inject
    FacilityRepository repository;

    @Inject
    SpaceRepository spaceRepository;

    private void validateFacility(Facility facility){
        if(facility.name() == null || facility.name().isBlank()){
            throw new InvalidInputException("Facility name required");
        }
        if(facility.address() == null || facility.address().isBlank()){
            throw new InvalidInputException("Facility address required");
        }
        if(facility.city() == null || facility.city().isBlank()) {
            throw new InvalidInputException("Facility city required");
        }
    }

    public Facility createFacility(Facility facility){
        validateFacility(facility);
        return repository.create(facility);
    }

    public List<Facility> getFacilities(String name, String city, String sport, Integer limit, Integer offset){
        if( limit!=null && limit <= 0 ){
            throw new InvalidInputException("Invalid limit");
        }
        if( offset!=null && offset < 0 ){
            throw new InvalidInputException("Invalid offset");
        }

        return filterFacilities(name, city, sport).stream()
                .filter(facility -> city == null || facility.city().equalsIgnoreCase(city))
                .skip(offset == null ? 0 : offset)
                .limit(limit == null ? 20 : limit)
                .toList();

    }


    public Facility updateFacility(Long id, Facility changes) {

        Facility existing = getFacility(id);

        Facility facility = new Facility(
                existing.id(),
                changes.name() != null ? changes.name() : existing.name(),
                changes.address() != null ? changes.address() : existing.address(),
                changes.city() != null ? changes.city() : existing.city(),
                changes.description() != null ? changes.description() : existing.description()
        );

        validateFacility(facility);

        if (!repository.update(facility)) {
            throw new ResourceNotFoundException("Facility not found");
        }

        return facility;
    }

    public void deleteFacility(Long id){
        getFacility(id);
        if (!spaceRepository.findByFacilityId(id).isEmpty()) {
            throw new BusinessConflictException("Facility contains existing spaces");
        }
        if (!repository.delete(id)) {
            throw new ResourceNotFoundException("Facility not found");
        }
    }

    public Facility getFacility(Long id) {
        return  repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Facility not found"));
    }


    public long countFacilities(String name, String city, String sport) {
        return filterFacilities(name, city, sport).size();
    }

    private List<Facility> filterFacilities(String name, String city, String sport) {
        return repository.findAll().stream()
                .filter(facility -> name == null || facility.name().toLowerCase().contains(name.toLowerCase()))
                .filter(facility -> city == null || facility.city().equalsIgnoreCase(city))
                .filter(facility -> sport == null || spaceRepository.findByFacilityId(facility.id()).stream()
                        .anyMatch(space -> sport.equalsIgnoreCase(space.sport())))
                .toList();
    }

}