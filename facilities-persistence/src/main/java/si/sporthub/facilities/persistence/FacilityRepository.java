package si.sporthub.facilities.persistence;

import jakarta.enterprise.context.ApplicationScoped;
import si.sporthub.facilities.model.Facility;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class FacilityRepository {
    private final List<Facility> facilities = new ArrayList<>();

    private static final UUID MOCK_MANAGER_ID =
            UUID.fromString("00000000-0000-4000-8000-000000000001");

    public Facility create(Facility facility){
        Facility created = new Facility(
                UUID.randomUUID(),
                MOCK_MANAGER_ID,
                facility.name(),
                facility.address(),
                facility.city(),
                facility.phoneNumber(),
                facility.email(),
                facility.description()
        );
        facilities.add(created);
        return created;
    }

    public List<Facility> findAll() {

        return new ArrayList<>(facilities);
    }

    public Optional<Facility> findById(UUID id) {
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

    public boolean delete(UUID id) {

        return facilities.removeIf(facility -> facility.id().equals(id));
    }
}
