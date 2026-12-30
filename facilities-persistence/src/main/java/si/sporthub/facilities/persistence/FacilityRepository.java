package si.sporthub.facilities.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import si.sporthub.facilities.model.Facility;
import si.sporthub.facilities.persistence.entity.FacilityEntity;
import si.sporthub.facilities.persistence.mapper.FacilityMapper;
import si.sporthub.facilities.persistence.repository.FacilityPanacheRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
@Transactional
public class FacilityRepository {

    @Inject
    FacilityPanacheRepository repository;

    private static final UUID MOCK_MANAGER_ID =
            UUID.fromString("00000000-0000-4000-8000-000000000001");

    public Facility create(Facility facility){
        FacilityEntity entity = FacilityMapper.toEntity(facility);
        entity.setManagerId(MOCK_MANAGER_ID);
        repository.persist(entity);
        return FacilityMapper.toModel(entity);
    }

    public List<Facility> findAll() {
        return repository.listAll().stream()
                .map(FacilityMapper::toModel)
                .toList();
    }

    public Optional<Facility> findById(UUID id) {
        return repository.findByIdOptional(id)
                .map(FacilityMapper::toModel);
    }

    public boolean update(Facility facility) {
        Optional<FacilityEntity> result = repository.findByIdOptional(facility.id());
        if (result.isEmpty()) {
            return false;
        }
        FacilityMapper.updateEntity(facility,result.get());
        return true;
    }

    public boolean delete(UUID id) {
        return repository.deleteById(id);
    }
}
