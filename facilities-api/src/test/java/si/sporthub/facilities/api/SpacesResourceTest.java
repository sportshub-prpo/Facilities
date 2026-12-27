package si.sporthub.facilities.api;

import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.openapitools.model.Space;
import org.openapitools.model.SpaceRequest;
import org.openapitools.model.UpdateSpaceRequest;
import si.sporthub.facilities.services.SpaceService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SpacesResourceTest {

    @Mock
    SpaceService service;

    @InjectMocks
    SpacesResource resource;

    private final UUID spaceId = UUID.randomUUID();
    private final UUID facilityId = UUID.randomUUID();

    private final si.sporthub.facilities.model.Space space =
            new si.sporthub.facilities.model.Space(
                    spaceId, facilityId, "Tenisko igrisce", "TENNIS",
                    false, 4, BigDecimal.valueOf(20), Set.of(), 60, "Zunanje igrisce");

    @Test
    void testGetSpace() {
        when(service.getSpace(spaceId)).thenReturn(space);

        Response response = resource.getSpace(spaceId);
        Space result = (Space) response.getEntity();

        assertEquals(200, response.getStatus());
        assertEquals(spaceId, result.getId());
        assertEquals(facilityId, result.getFacilityId());
        assertEquals("Tenisko igrisce", result.getName());
        assertEquals("TENNIS", result.getSport());
        assertEquals(BigDecimal.valueOf(20), result.getPricePerHour());
    }

    @Test
    void testGetSpaces() {
        when(service.getSpaces(null, null, "TENNIS", null, null, null,
                null, null, "name", "ASC", 20, 0))
                .thenReturn(List.of(space));
        when(service.countSpaces(null, null, "TENNIS", null, null, null,
                null, null)).thenReturn(1L);

        Response response = resource.getSpaces(null, null, "TENNIS", null, null, null,
                null, null, "name", "ASC", 20, 0);
        List<?> result = (List<?>) response.getEntity();

        assertEquals(200, response.getStatus());
        assertEquals(1, result.size());
        assertEquals("1", response.getHeaderString("X-Total-Count"));
    }

    @Test
    void testGetFacilitySpaces() {
        when(service.getSpacesByFacility(facilityId, null, "TENNIS", null, null, null,
                null, null, "name", "ASC", 20, 0))
                .thenReturn(List.of(space));
        when(service.countSpacesByFacility(facilityId, null, "TENNIS", null, null, null,
                null, null)).thenReturn(1L);

        Response response = resource.getFacilitySpaces(facilityId, null, "TENNIS", null, null, null,
                null, null, "name", "ASC", 20, 0);
        List<?> result = (List<?>) response.getEntity();

        assertEquals(200, response.getStatus());
        assertEquals(1, result.size());
        assertEquals("1", response.getHeaderString("X-Total-Count"));
    }

    @Test
    void testCreateSpace() {
        when(service.createSpace(any(), any())).thenReturn(space);

        SpaceRequest request = new SpaceRequest()
                .name("Tenisko igrisce")
                .sport("TENNIS")
                .indoor(false)
                .capacity(4)
                .pricePerHour(BigDecimal.valueOf(20))
                .openingHours(Set.of())
                .slotDurationMinutes(60)
                .description("Zunanje igrisce");

        Response response = resource.createSpace(facilityId, request);
        Space result = (Space) response.getEntity();

        assertEquals(201, response.getStatus());
        assertEquals(spaceId, result.getId());
        assertEquals(facilityId, result.getFacilityId());
        assertEquals("Tenisko igrisce", result.getName());
        assertEquals("Zunanje igrisce", result.getDescription());
    }

    @Test
    void testUpdateSpace() {
        si.sporthub.facilities.model.Space updated =
                new si.sporthub.facilities.model.Space(
                        spaceId, facilityId, "Novo igrisce", space.sport(),
                        space.indoor(), space.capacity(), space.price(),
                        space.openingHours(), space.slotDuration(), space.description());

        when(service.updateSpace(any(), any())).thenReturn(updated);

        UpdateSpaceRequest request = new UpdateSpaceRequest().name("Novo igrisce");

        Response response = resource.updateSpace(spaceId, request);
        Space result = (Space) response.getEntity();

        assertEquals(200, response.getStatus());
        assertEquals(spaceId, result.getId());
        assertEquals(facilityId, result.getFacilityId());
        assertEquals("Novo igrisce", result.getName());
    }

    @Test
    void testDeleteSpace() {
        Response response = resource.deleteSpace(spaceId);

        assertEquals(204, response.getStatus());
        verify(service).deleteSpace(spaceId);
    }
}
