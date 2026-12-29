package si.sporthub.facilities.persistence.mapper;
import si.sporthub.facilities.model.Facility;
import si.sporthub.facilities.persistence.entity.FacilityEntity;

public class FacilityMapper {

    public static FacilityEntity toEntity(Facility facility) {
        FacilityEntity entity = new FacilityEntity();
        updateEntity(facility, entity);
        return entity;
    }

    public static Facility toModel(FacilityEntity entity) {
        return new Facility(
                entity.getId(),
                entity.getManagerId(),
                entity.getName(),
                entity.getAddress(),
                entity.getCity(),
                entity.getPhoneNumber(),
                entity.getEmail(),
                entity.getDescription()
        );
    }

    public static void updateEntity(Facility facility, FacilityEntity entity) {
        entity.setManagerId(facility.managerId());
        entity.setName(facility.name());
        entity.setAddress(facility.address());
        entity.setCity(facility.city());
        entity.setPhoneNumber(facility.phoneNumber());
        entity.setEmail(facility.email());
        entity.setDescription(facility.description());
    }
}