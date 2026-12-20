package si.sporthub.facilities.api;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;
import org.openapitools.api.SpacesApi;
import org.openapitools.model.Space;
import org.openapitools.model.SpaceRequest;
import org.openapitools.model.UpdateSpaceRequest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@ApplicationScoped
public class SpacesResource implements SpacesApi {

    private final List<Space> spaces = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @Override
    public Response createSpace(Long facilityId, SpaceRequest spaceRequest) {
        Space space = new Space();
        space.setId(nextId.getAndIncrement());
        space.setFacilityId(facilityId);
        space.setName(spaceRequest.getName());
        space.setSport(spaceRequest.getSport());
        space.setIndoor(spaceRequest.getIndoor());
        space.setCapacity(spaceRequest.getCapacity());
        space.setPricePerHour(spaceRequest.getPricePerHour());
        space.setSlotDurationMinutes(spaceRequest.getSlotDurationMinutes());
        space.setOpeningHours(spaceRequest.getOpeningHours());
        space.setDescription(spaceRequest.getDescription());
        spaces.add(space);
        return Response.status(Response.Status.CREATED).entity(space).build();
    }

    @Override
    public Response deleteSpace(Long spaceId) {
        for (Space space : spaces) {
            if (space.getId().equals(spaceId)) {
                spaces.remove(space);
                return Response.noContent().build();
            }
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @Override
    public Response getFacilitySpaces(Long facilityId, String name, String sport, Boolean indoor, BigDecimal minPrice, BigDecimal maxPrice, Integer minCapacity, Integer slotDuration, String sortBy, String order, Integer limit, Integer offset) {
        List<Space> result = new ArrayList<>();
        for (Space space : spaces) {
            if (space.getFacilityId().equals(facilityId)) {
                result.add(space);
            }
        }
        return Response.ok(result).build();
    }

    @Override
    public Response getSpace(Long spaceId) {
        for (Space space : spaces) {
            if (space.getId().equals(spaceId)) {
                return Response.ok(space).build();
            }
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @Override
    public Response getSpaces(String name, String city, String sport, Boolean indoor, BigDecimal minPrice, BigDecimal maxPrice, Integer minCapacity, Integer slotDuration, String sortBy, String order, Integer limit, Integer offset) {
        return Response.ok(spaces).build();
    }

    @Override
    public Response updateSpace(Long spaceId, UpdateSpaceRequest updateSpaceRequest) {
        for (Space space : spaces) {
            if (space.getId().equals(spaceId)) {
                if (updateSpaceRequest.getName() != null)
                    space.setName(updateSpaceRequest.getName());
                if (updateSpaceRequest.getSport() != null)
                    space.setSport(updateSpaceRequest.getSport());
                if (updateSpaceRequest.getIndoor() != null)
                    space.setIndoor(updateSpaceRequest.getIndoor());
                if (updateSpaceRequest.getCapacity() != null)
                    space.setCapacity(updateSpaceRequest.getCapacity());
                if (updateSpaceRequest.getPricePerHour() != null)
                    space.setPricePerHour(updateSpaceRequest.getPricePerHour());
                if (updateSpaceRequest.getSlotDurationMinutes() != null)
                    space.setSlotDurationMinutes(updateSpaceRequest.getSlotDurationMinutes());
                if (updateSpaceRequest.getOpeningHours() != null)
                    space.setOpeningHours(updateSpaceRequest.getOpeningHours());
                if (updateSpaceRequest.getDescription() != null)
                    space.setDescription(updateSpaceRequest.getDescription());
                return Response.ok(space).build();
            }
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }


    public SpacesResource() {
        Space space = new Space();
        space.setId(nextId.getAndIncrement());
        space.setFacilityId(1L);
        space.setName("Nogometno igrišče");
        spaces.add(space);

        Space space2 = new Space();
        space2.setId(nextId.getAndIncrement());
        space2.setFacilityId(1L);
        space2.setName("Košarkarsko igrišče");
        spaces.add(space2);
    }
}
