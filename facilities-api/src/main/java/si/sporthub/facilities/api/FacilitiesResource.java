package si.sporthub.facilities.api;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.Response;
import org.openapitools.model.Facility;
import si.sporthub.facilities.api.dto.FacilityRequest;
import si.sporthub.facilities.api.dto.UpdateFacilityRequest;
import si.sporthub.facilities.api.generated.FacilitiesApi;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@ApplicationScoped
public class FacilitiesResource implements FacilitiesApi {

    private final List<Facility> facilities = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @Override
    public Response createFacility(FacilityRequest facilityRequest) {
        Facility facility = new Facility();
        facility.setId(nextId.getAndIncrement());
        facility.setName(facilityRequest.getName());
        facility.setAddress(facilityRequest.getAddress());
        facility.setCity(facilityRequest.getCity());
        facility.setDescription(facilityRequest.getDescription());
        facility.setPhoneNumber(facilityRequest.getPhoneNumber());
        facility.setEmail(facilityRequest.getEmail());
        facilities.add(facility);
        return Response.status(Response.Status.CREATED).entity(facility).build();
    }

    @Override
    public Response deleteFacility(Long facilityId) {
        for (Facility facility : facilities) {
            if (facility.getId().equals(facilityId)) {
                facilities.remove(facility);
                return Response.noContent().build();
            }
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @Override
    public Response getFacilities(String name, String city, String sport, Integer limit, Integer offset) {
        return Response.ok(facilities).build();
    }

    @Override
    public Response getFacility(Long facilityId) {
        for(Facility facility : facilities){
            if(facility.getId().equals(facilityId)){
                return Response.ok(facility).build();
            }
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @Override
    public Response updateFacility(Long facilityId, UpdateFacilityRequest updateFacilityRequest) {
        for(Facility facility : facilities){
            if(facility.getId().equals(facilityId)){
                if (updateFacilityRequest.getName() != null)
                    facility.setName(updateFacilityRequest.getName());
                if (updateFacilityRequest.getAddress() != null)
                    facility.setAddress(updateFacilityRequest.getAddress());
                if (updateFacilityRequest.getCity() != null)
                    facility.setCity(updateFacilityRequest.getCity());
                if (updateFacilityRequest.getDescription() != null)
                    facility.setDescription(updateFacilityRequest.getDescription());
                if (updateFacilityRequest.getPhoneNumber() != null)
                    facility.setPhoneNumber(updateFacilityRequest.getPhoneNumber());
                if (updateFacilityRequest.getEmail() != null)
                    facility.setEmail(updateFacilityRequest.getEmail());
                return Response.ok(facility).build();
            }
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    public FacilitiesResource() {
        Facility facility = new Facility();
        facility.setId(nextId.getAndIncrement());
        facility.setName("Športni center Ljubljana");
        facility.setAddress("Športna ulica 10");
        facility.setCity("Ljubljana");
        facilities.add(facility);

        Facility facility2 = new Facility();
        facility2.setId(nextId.getAndIncrement());
        facility.setName("Športni center Ljubljana");
        facility.setAddress("Športna ulica 10");
        facility.setCity("Ljubljana");
        facilities.add(facility2);

        Facility facility3 = new Facility();
        facility3.setId(nextId.getAndIncrement());
        facility.setName("Športni center Ljubljana");
        facility.setAddress("Športna ulica 10");
        facility.setCity("Ljubljana");
        facilities.add(facility3);
    }

}
