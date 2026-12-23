package si.sporthub.facilities.services;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import si.sporthub.facilities.model.Facility;
import si.sporthub.facilities.persistence.FacilityRepository;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class FacilityService {

    @Inject
    FacilityRepository repository;

    private void validateFacility(Facility facility){
        if(facility.name() == null || facility.name().isBlank()){
            throw new IllegalArgumentException("Facility name required");
        }
        if(facility.address() == null || facility.address().isBlank()){
            throw new IllegalArgumentException("Facility address required");
        }
        if(facility.city() == null || facility.city().isBlank()){
            throw new IllegalArgumentException("Facility city required");
        }
    }

    public Facility createFacility(Facility facility){
        validateFacility(facility);
        return repository.create(facility);
    }

    public List<Facility> getFacilities(String city, Integer limit, Integer offset){
        if( limit!=null && limit <= 0 ){
            throw new IllegalArgumentException("Ivalid limit");
        }
        if( offset!=null && offset < 0 ){
            throw new IllegalArgumentException("Ivalid offset");
        }

        return repository.findAll().stream()
                .filter(facility -> city == null || facility.city().equalsIgnoreCase(city))
                .skip(offset == null ? 0 : offset)
                .limit(limit == null ? Long.MAX_VALUE : limit)
                .toList();

    }

    public Optional<Facility> updateFacility(Long id, Facility changes) {
        Optional<Facility> res = repository.findById(id);
        if(res.isEmpty())
            return Optional.empty();

        Facility existing = res.get();
        Facility facility = new Facility(
                existing.id(),
                changes.name() != null ? changes.name() : existing.name(),
                changes.address() != null ? changes.address() : existing.address(),
                changes.city() != null ? changes.city() : existing.city(),
                changes.description() != null ? changes.description() : existing.description()
        );

        repository.update(facility);
        return Optional.of(facility);
    }

    public boolean deleteFacility(Long id){

        return repository.delete(id);
    }

    public Optional<Facility> getFacility(Long id) {

        return repository.findById(id);
    }
}