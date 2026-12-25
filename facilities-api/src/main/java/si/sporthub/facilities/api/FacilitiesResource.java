package si.sporthub.facilities.api;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import org.openapitools.model.FacilityRequest;
import org.openapitools.model.UpdateFacilityRequest;
import org.openapitools.api.FacilitiesApi;
import si.sporthub.facilities.api.mapper.FacilityMapper;
import si.sporthub.facilities.services.FacilityService;


@ApplicationScoped
public class FacilitiesResource implements FacilitiesApi {

    @Inject
    FacilityService facilityService;

    @Override
    public Response createFacility(FacilityRequest facilityRequest) {
            return Response.status(Response.Status.CREATED)
                    .entity(FacilityMapper.toDto(facilityService.createFacility(FacilityMapper.toModel(facilityRequest))))
                    .build();
    }

    @Override
    public Response deleteFacility(Long facilityId) {
        if (!facilityService.deleteFacility(facilityId)) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.noContent().build();
    }

    @Override
    public Response getFacilities(String name, String city, String sport, Integer limit, Integer offset) {
        return Response.ok(facilityService.getFacilities(city, limit, offset)
                .stream()
                .map(FacilityMapper::toDto)
                .toList()).build();
    }

    @Override
    public Response getFacility(Long facilityId) {
        return facilityService.getFacility(facilityId)
                .map(facility -> Response.ok(FacilityMapper.toDto(facility)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @Override
    public Response updateFacility(Long facilityId, UpdateFacilityRequest updateFacilityRequest) {
        return facilityService.updateFacility(facilityId, FacilityMapper.toModel(updateFacilityRequest))
                .map(facility -> Response.ok(FacilityMapper.toDto(facility)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

}
