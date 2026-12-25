package si.sporthub.facilities.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import si.sporthub.facilities.model.Space;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@ApplicationScoped
public class SpaceRepository {
    private final List<Space> spaces = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public Space create(Space space){
        Space created  = new Space(
                nextId.getAndIncrement(),
                space.facilityId(),
                space.name(),
                space.sport(),
                space.indoor(),
                space.capacity(),
                space.price(),
                space.openingHours(),
                space.slotDuration()
        );
        spaces.add(created);
        return space;
    }

    public List<Space> findAll() {
        return new ArrayList<>(spaces);
    }

    public Optional<Space> findById(Long id) {
        return spaces.stream()
                .filter(space -> space.id().equals(id))
                .findFirst();
    }

    public boolean update(Space space) {
        for (int i = 0; i < spaces.size(); i++) {
            if (spaces.get(i).id().equals(space.id())) {
                spaces.set(i, space);
                return true;
            }
        }
        return false;
    }

    public boolean delete(Long id) {
        return spaces.removeIf(space -> space.id().equals(id));
    }

    public List<Space> findByFacilityId(Long facilityId) {
        return spaces.stream()
                .filter(space -> space.facilityId().equals(facilityId))
                .toList();
    }

}
