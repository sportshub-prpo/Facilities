package si.sporthub.facilities.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import si.sporthub.facilities.model.Facility;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@ApplicationScoped
public class FacilityRepository {
    private final List<Facility> facilities = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public Facility create(Facility facility){
        Facility created = new Facility(
                nextId.getAndIncrement(),
                facility.name(),
                facility.address(),
                facility.city(),
                facility.description()
        );
        facilities.add(created);
        return facility;
    }

    public List<Facility> findAll() {
        return new ArrayList<>(facilities);
    }

    public Optional<Facility> findById(Long id) {
        return facilities.stream()
                .filter(facility -> facility.id().equals(id))
                .findFirst();
    }

    public boolean update(Facility facility) {
        for (int i = 0; i < facilities.size(); i++) {
            if (facilities.get(i).id().equals(facility.id())) {
                facilities.set(i, facility);
                return true;
            }
        }
        return false;
    }

    public boolean delete(Long id) {

        return facilities.removeIf(facility -> facility.id().equals(id));
    }
}
