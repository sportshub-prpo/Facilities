package si.sporthub.facilities.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import si.sporthub.facilities.model.Space;
import si.sporthub.facilities.persistence.entity.SpaceEntity;
import si.sporthub.facilities.persistence.mapper.SpaceMapper;
import si.sporthub.facilities.persistence.repository.SpacePanacheRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
@Transactional
public class SpaceRepository {

    @Inject
    SpacePanacheRepository repository;

    public Space create(Space space) {
        SpaceEntity entity = SpaceMapper.toEntity(space);
        repository.persist(entity);
        return SpaceMapper.toModel(entity);
    }

    public List<Space> findAll() {
        return repository.listAll().stream()
                .map(SpaceMapper::toModel)
                .toList();
    }

    public Optional<Space> findById(UUID id) {
        return repository.findByIdOptional(id)
                .map(SpaceMapper::toModel);
    }

    public boolean update(Space space) {
        Optional<SpaceEntity> result = repository.findByIdOptional(space.id());
        if (result.isEmpty()) {
            return false;
        }
        SpaceMapper.updateEntity(space, result.get());
        return true;
    }


    public boolean delete(UUID id) {
        return repository.deleteById(id);
    }

    public List<Space> findByFacilityId(UUID facilityId) {
        return repository.findByFacilityId(facilityId).stream()
                .map(SpaceMapper::toModel)
                .toList();
    }

}
