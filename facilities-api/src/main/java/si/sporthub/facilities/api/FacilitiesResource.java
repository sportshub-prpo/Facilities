package si.sporthub.facilities.api;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import org.openapitools.model.FacilityRequest;
import org.openapitools.model.UpdateFacilityRequest;
import org.openapitools.api.FacilitiesApi;
import si.sporthub.facilities.api.mapper.FacilityMapper;
import si.sporthub.facilities.services.FacilityService;

import java.util.UUID;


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
    public Response deleteFacility(UUID facilityId) {

        facilityService.deleteFacility(facilityId);
        return Response.noContent().build();
    }

    @Override
    public Response getFacilities(String name, String city, String sport, Integer limit, Integer offset) {
        return Response.ok(facilityService.getFacilities(name, city, sport, limit, offset)
                .stream()
                .map(FacilityMapper::toDto)
                .toList())
                .header("X-Total-Count", facilityService.countFacilities(name, city, sport))
                .build();

    }

    @Override
    public Response getFacility(UUID facilityId) {

        return Response.ok(FacilityMapper.toDto(facilityService.getFacility(facilityId)))
                .build();
    }

    @Override
    public Response updateFacility(UUID facilityId, UpdateFacilityRequest updateFacilityRequest) {

        return Response.ok(FacilityMapper.toDto(facilityService.updateFacility(facilityId, FacilityMapper.toModel(updateFacilityRequest))))
                .build();

    }

}
