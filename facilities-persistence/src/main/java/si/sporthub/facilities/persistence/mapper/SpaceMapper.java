package si.sporthub.facilities.persistence.mapper;
import si.sporthub.facilities.model.Space;
import si.sporthub.facilities.model.OpeningHours;
import si.sporthub.facilities.persistence.entity.SpaceEntity;
import si.sporthub.facilities.persistence.entity.OpeningHoursEmbeddable;
import java.util.HashSet;
import java.util.Set;
public class SpaceMapper {

    public static SpaceEntity toEntity(Space space) {
        SpaceEntity entity = new SpaceEntity();
        updateEntity(space, entity);
        return entity;
    }

    public static Space toModel(SpaceEntity entity) {
        Set<OpeningHours> openingHours = new HashSet<>();

        for (OpeningHoursEmbeddable hours : entity.getOpeningHours()) {
            openingHours.add(new OpeningHours(
                    hours.day(),
                    hours.openingTime(),
                    hours.closingTime()
            ));
        }
        return new Space(
                entity.getId(),
                entity.getFacilityId(),
                entity.getName(),
                entity.getSport(),
                entity.getIndoor(),
                entity.getCapacity(),
                entity.getPrice(),
                openingHours,
                entity.getSlotDuration(),
                entity.getDescription()
        );
    }

    public static void updateEntity(Space space, SpaceEntity entity) {
        entity.setFacilityId(space.facilityId());
        entity.setName(space.name());
        entity.setSport(space.sport());
        entity.setIndoor(space.indoor());
        entity.setCapacity(space.capacity());
        entity.setPrice(space.price());
        entity.setSlotDuration(space.slotDuration());
        entity.setDescription(space.description());
        entity.getOpeningHours().clear();
        if (space.openingHours() != null) {
            for (OpeningHours hours : space.openingHours()) {
                entity.getOpeningHours().add(new OpeningHoursEmbeddable(
                        hours.day(),
                        hours.openingTime(),
                        hours.closingTime()
                ));
            }
        }
    }
}