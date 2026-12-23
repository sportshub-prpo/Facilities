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


@ApplicationScoped
public class SpacesResource implements SpacesApi {

    @Inject
    SpaceService spaceService;

    @Override
    public Response createSpace(Long facilityId, SpaceRequest request) {
        return Response.status(Response.Status.CREATED)
                .entity(SpaceMapper.toDto(spaceService.createSpace(facilityId, SpaceMapper.toModel(request))))
                .build();
    }

    @Override
    public Response deleteSpace(Long spaceId) {
        if (!spaceService.deleteSpace(spaceId)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.noContent().build();
    }

    @Override
    public Response getFacilitySpaces(Long facilityId, String name, String sport, Boolean indoor, BigDecimal minPrice, BigDecimal maxPrice, Integer minCapacity, Integer slotDuration, String sortBy, String order, Integer limit, Integer offset) {
        return Response.ok(spaceService.getSpacesByFacility(facilityId)
                .stream()
                .map(SpaceMapper::toDto)
                .toList()).build();
    }

    @Override
    public Response getSpace(Long spaceId) {
        return spaceService.getSpace(spaceId)
                .map(space -> Response.ok(SpaceMapper.toDto(space)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @Override
    public Response getSpaces(String name, String city, String sport, Boolean indoor, BigDecimal minPrice, BigDecimal maxPrice, Integer minCapacity, Integer slotDuration, String sortBy, String order, Integer limit, Integer offset) {
        return Response.ok(spaceService.getSpaces(sport, indoor, limit, offset)
                .stream()
                .map(SpaceMapper::toDto)
                .toList()).build();
    }

    @Override
    public Response updateSpace(Long spaceId, UpdateSpaceRequest updateSpaceRequest) {
        return spaceService.updateSpace(spaceId, SpaceMapper.toModel(updateSpaceRequest))
                .map(space -> Response.ok(SpaceMapper.toDto(space)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());

    }

}
