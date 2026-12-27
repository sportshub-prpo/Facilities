package si.sporthub.facilities.api;

import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.Facility;
import org.openapitools.model.FacilityRequest;
import org.openapitools.model.UpdateFacilityRequest;
import si.sporthub.facilities.services.FacilityService;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FacilitiesResourceTest {

    @Mock
    FacilityService service;

    @InjectMocks
    FacilitiesResource resource;

    private final UUID facilityId = UUID.randomUUID();
    private final UUID managerId = UUID.randomUUID();

    private final si.sporthub.facilities.model.Facility facility =
            new si.sporthub.facilities.model.Facility(
                    facilityId, managerId, "Sportni center", "Sportna ulica 10",
                    "Kamnik", "031123456", "info@example.com", "Sportni center");

    @Test
    void testGetFacility() {
        when(service.getFacility(facilityId)).thenReturn(facility);

        Response response = resource.getFacility(facilityId);
        Facility result = (Facility) response.getEntity();

        assertEquals(200, response.getStatus());
        assertEquals(facilityId, result.getId());
        assertEquals(managerId, result.getManagerId());
        assertEquals("Sportni center", result.getName());
        assertEquals("Kamnik", result.getCity());
    }

    @Test
    void testGetFacilities() {
        when(service.getFacilities(null, "Kamnik", null, 20, 0))
                .thenReturn(List.of(facility));
        when(service.countFacilities(null, "Kamnik", null)).thenReturn(1L);

        Response response = resource.getFacilities(null, "Kamnik", null, 20, 0);
        List<?> result = (List<?>) response.getEntity();

        assertEquals(200, response.getStatus());
        assertEquals(1, result.size());
        assertEquals("1", response.getHeaderString("X-Total-Count"));
    }

    @Test
    void testCreateFacility() {
        when(service.createFacility(any())).thenReturn(facility);

        FacilityRequest request = new FacilityRequest()
                .name("Sportni center")
                .address("Sportna ulica 10")
                .city("Kamnik")
                .phoneNumber("031123456")
                .email("info@example.com")
                .description("Sportni center");

        Response response = resource.createFacility(request);
        Facility result = (Facility) response.getEntity();

        assertEquals(201, response.getStatus());
        assertEquals(facilityId, result.getId());
        assertEquals(managerId, result.getManagerId());
        assertEquals("Sportni center", result.getName());
        assertEquals("031123456", result.getPhoneNumber());
        assertEquals("info@example.com", result.getEmail());
    }

    @Test
    void testUpdateFacility() {
        si.sporthub.facilities.model.Facility updated =
                new si.sporthub.facilities.model.Facility(
                        facilityId, managerId, "Nov center", facility.address(),
                        facility.city(), facility.phoneNumber(), facility.email(),
                        facility.description());

        when(service.updateFacility(any(), any())).thenReturn(updated);

        UpdateFacilityRequest request = new UpdateFacilityRequest().name("Nov center");

        Response response = resource.updateFacility(facilityId, request);
        Facility result = (Facility) response.getEntity();

        assertEquals(200, response.getStatus());
        assertEquals(facilityId, result.getId());
        assertEquals("Nov center", result.getName());
        assertEquals("Kamnik", result.getCity());
    }

    @Test
    void testDeleteFacility() {
        Response response = resource.deleteFacility(facilityId);

        assertEquals(204, response.getStatus());
        verify(service).deleteFacility(facilityId);
    }
}
