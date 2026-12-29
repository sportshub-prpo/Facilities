package si.sporthub.facilities.persistence.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import si.sporthub.facilities.persistence.entity.FacilityEntity;
import java.util.UUID;

@ApplicationScoped
public class FacilityPanacheRepository implements PanacheRepositoryBase<FacilityEntity, UUID> {
}