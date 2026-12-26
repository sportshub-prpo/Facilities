package si.sporthub.facilities.api;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import org.openapitools.api.SpacesApi;
import org.openapitools.model.SpaceRequest;
import org.openapitools.model.UpdateSpaceRequest;
import si.sporthub.facilities.api.mapper.SpaceMapper;
import si.sporthub.facilities.services.SpaceService;

import java.math.BigDecimal;
import java.util.UUID;


@ApplicationScoped
public class SpacesResource implements SpacesApi {

    @Inject
    SpaceService spaceService;

    @Override
    public Response createSpace(UUID facilityId, SpaceRequest request) {
        return Response.status(Response.Status.CREATED)
                .entity(SpaceMapper.toDto(spaceService.createSpace(facilityId, SpaceMapper.toModel(request))))
                .build();
    }

    @Override
    public Response deleteSpace(UUID spaceId) {
        spaceService.deleteSpace(spaceId);
        return Response.noContent().build();
    }

    @Override
    public Response getFacilitySpaces(UUID facilityId, String name, String sport, Boolean indoor, BigDecimal minPrice, BigDecimal maxPrice, Integer minCapacity, Integer slotDuration, String sortBy, String order, Integer limit, Integer offset) {
        return Response.ok(spaceService.getSpacesByFacility(facilityId, name, sport, indoor,
                            minPrice, maxPrice, minCapacity, slotDuration, sortBy, order, limit, offset)
                .stream()
                .map(SpaceMapper::toDto)
                .toList())
                .header("X-Total-Count", spaceService.countSpacesByFacility(facilityId, name, sport, indoor,
                        minPrice, maxPrice, minCapacity, slotDuration))
                .build();
    }

    @Override
    public Response getSpace(UUID spaceId) {
        return Response.ok(SpaceMapper.toDto(spaceService.getSpace(spaceId)))
                .build();
    }

    @Override
    public Response getSpaces(String name, String city, String sport, Boolean indoor, BigDecimal minPrice, BigDecimal maxPrice, Integer minCapacity, Integer slotDuration, String sortBy, String order, Integer limit, Integer offset) {

        return Response.ok(spaceService.getSpaces(name, city, sport, indoor,
                        minPrice, maxPrice, minCapacity, slotDuration, sortBy, order, limit, offset)
                .stream()
                .map(SpaceMapper::toDto)
                .toList())
                .header("X-Total-Count", spaceService.countSpaces(name, city, sport, indoor,
                         minPrice, maxPrice, minCapacity, slotDuration))
                .build();
    }

    @Override
    public Response updateSpace(UUID spaceId, UpdateSpaceRequest updateSpaceRequest) {

        return Response.ok(SpaceMapper.toDto(spaceService.updateSpace(spaceId,SpaceMapper.toModel(updateSpaceRequest))))
                .build();

    }

}
