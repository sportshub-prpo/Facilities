package si.sporthub.facilities.persistence.repository;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import si.sporthub.facilities.persistence.entity.SpaceEntity;
import java.util.UUID;
import java.util.List;

@ApplicationScoped
public class SpacePanacheRepository implements PanacheRepositoryBase<SpaceEntity, UUID> {
    public List<SpaceEntity> findByFacilityId(UUID facilityId) {
        return list("facilityId", facilityId); //SELECT * FROM spaces WHERE facility_id = ?;
    }
}