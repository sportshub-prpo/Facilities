package si.sporthub.facilities.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.sporthub.facilities.model.Facility;
import si.sporthub.facilities.model.Space;
import si.sporthub.facilities.persistence.FacilityRepository;
import si.sporthub.facilities.persistence.SpaceRepository;
import si.sporthub.facilities.services.exception.BusinessConflictException;
import si.sporthub.facilities.services.exception.InvalidInputException;
import si.sporthub.facilities.services.exception.ResourceNotFoundException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FacilityServiceTest {

    @Mock
    FacilityRepository repository;

    @Mock
    SpaceRepository spaceRepository;

    @InjectMocks
    FacilityService service;

    private static final UUID ID = UUID.fromString("00000000-0000-4000-8000-000000000010");
    private static final UUID MANAGER_ID = UUID.fromString("00000000-0000-4000-8000-000000000001");

    // Test data: an existing facility and input for creating one.
    private Facility existingFacility() {
        return new Facility(ID, MANAGER_ID, "Sportni center Kamnik", "Sportna ulica 10",
                "Kamnik", "031123456", "info@example.com", "Sportni center");
    }

    private static Facility request(String name, String address, String city,
                                    String phoneNumber, String email, String description) {
        return new Facility(null, null, name, address, city, phoneNumber, email, description);
    }

    private Space space(UUID facilityId, String sport) {
        return new Space(UUID.randomUUID(), facilityId, "Igrisce", sport, false,
                4, BigDecimal.valueOf(20), Set.of(), 60, null);
    }

    @Test
    void testCreateFacility() {
        Facility input = request("Sportni center", "Ulica 1", "Kamnik", null, null, null);
        Facility created = new Facility(ID, MANAGER_ID, "Sportni center", "Ulica 1",
                "Kamnik", null, null, null);
        when(repository.create(any(Facility.class))).thenReturn(created);

        Facility result = service.createFacility(input);

        assertEquals(created, result);
        verify(repository).create(any(Facility.class));
    }

    @Test
    void testCreateFacilityInvalidName() {
        Facility input = request("", "Ulica 1", "Kamnik", null, null, null);

        assertThrows(InvalidInputException.class, () -> service.createFacility(input));
        verify(repository, never()).create(any(Facility.class));
    }

    @Test
    void testCreateFacilityInvalidFields() {
        Facility invalidAddress = request("Center", "", "Kamnik", null, null, null);
        Facility invalidCity = request("Center", "Ulica 1", null, null, null, null);
        Facility invalidPhone = request("Center", "Ulica 1", "Kamnik", "", null, null);
        Facility invalidEmail = request("Center", "Ulica 1", "Kamnik", null, "", null);
        Facility invalidDescription = request("Center", "Ulica 1", "Kamnik", null, null, "D".repeat(1001));

        assertThrows(InvalidInputException.class, () -> service.createFacility(invalidAddress));
        assertThrows(InvalidInputException.class, () -> service.createFacility(invalidCity));
        assertThrows(InvalidInputException.class, () -> service.createFacility(invalidPhone));
        assertThrows(InvalidInputException.class, () -> service.createFacility(invalidEmail));
        assertThrows(InvalidInputException.class, () -> service.createFacility(invalidDescription));
        verify(repository, never()).create(any(Facility.class));
    }

    @Test
    void testGetFacility() {
        Facility facility = existingFacility();
        when(repository.findById(ID)).thenReturn(Optional.of(facility));

        assertEquals(facility, service.getFacility(ID));
        verify(repository).findById(ID);
    }

    @Test
    void testGetFacilityNotFound() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getFacility(ID));
        verify(repository).findById(ID);
    }

    @Test
    void testUpdateAllFacilityFields() {
        Facility changes = request("New center", "New address", "Ljubljana",
                "040123456", "new@example.com", "New description");
        Facility expected = new Facility(ID, MANAGER_ID, changes.name(), changes.address(),
                changes.city(), changes.phoneNumber(), changes.email(), changes.description());

        when(repository.findById(ID)).thenReturn(Optional.of(existingFacility()));
        when(repository.update(expected)).thenReturn(true);

        assertEquals(expected, service.updateFacility(ID, changes));
        verify(repository).update(expected);
    }

    @Test
    void testUpdateOnlyFacilityName() {
        Facility before = existingFacility();
        Facility changes = request("New name", null, null, null, null, null);
        Facility expected = new Facility(ID, MANAGER_ID, "New name", before.address(),
                before.city(), before.phoneNumber(), before.email(), before.description());
        when(repository.findById(ID)).thenReturn(Optional.of(before));
        when(repository.update(expected)).thenReturn(true);

        Facility result = service.updateFacility(ID, changes);

        assertEquals(expected, result);
        assertEquals(ID, result.id());
        assertEquals(MANAGER_ID, result.managerId());
        verify(repository).update(expected);
    }

    @Test
    void testUpdateFacilityEmptyRequest() {
        when(repository.findById(ID)).thenReturn(Optional.of(existingFacility()));

        assertThrows(InvalidInputException.class,
                () -> service.updateFacility(ID, request(null, null, null, null, null, null)));
        verify(repository, never()).update(any());
    }

    @Test
    void testUpdateFacilityInvalidName() {
        when(repository.findById(ID)).thenReturn(Optional.of(existingFacility()));

        assertThrows(InvalidInputException.class,
                () -> service.updateFacility(ID, request("", null, null, null, null, null)));
        verify(repository, never()).update(any());
    }

    @Test
    void testUpdateFacilityNotFound() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.updateFacility(ID, request("New name", null, null, null, null, null)));
        verify(repository, never()).update(any());
    }

    @Test
    void testDeleteFacility() {
        when(repository.findById(ID)).thenReturn(Optional.of(existingFacility()));
        when(spaceRepository.findByFacilityId(ID)).thenReturn(List.of());
        when(repository.delete(ID)).thenReturn(true);

        service.deleteFacility(ID);
        verify(repository).delete(ID);
    }

    @Test
    void testDeleteFacilityWithExistingSpaces() {
        when(repository.findById(ID)).thenReturn(Optional.of(existingFacility()));
        when(spaceRepository.findByFacilityId(ID)).thenReturn(List.of(space(ID, "TENNIS")));

        assertThrows(BusinessConflictException.class, () -> service.deleteFacility(ID));
        verify(spaceRepository).findByFacilityId(ID);
        verify(repository, never()).delete(any());
    }

    @Test
    void testDeleteFacilityNotFound() {
        when(repository.findById(ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.deleteFacility(ID));
        verify(repository, never()).delete(any());
        verifyNoInteractions(spaceRepository);
    }

    // Test data for filtering.

    private List<Facility> mockFacilities() {
        List<Facility> facilities = List.of(
                existingFacility(),
                new Facility(UUID.randomUUID(), MANAGER_ID, "Sportni center Ljubljana",
                        "Ulica 2", "Ljubljana", null, null, null),
                new Facility(UUID.randomUUID(), MANAGER_ID, "Tenis klub",
                        "Ulica 3", "Kamnik", null, null, null)
        );
        when(repository.findAll()).thenReturn(facilities);
        return facilities;
    }

    @Test
    void testFilterFacilitiesByNameAndCity() {
        List<Facility> facilities = mockFacilities();

        assertEquals(List.of(facilities.get(0), facilities.get(1)),
                service.getFacilities("CENTER", null, null, null, null));
        assertEquals(List.of(facilities.get(0), facilities.get(2)),
                service.getFacilities(null, "kAmNiK", null, null, null));
    }

    @Test
    void testFilterFacilitiesBySport() {
        List<Facility> facilities = mockFacilities();
        Facility a = facilities.get(0);
        Facility b = facilities.get(1);
        Facility c = facilities.get(2);
        when(spaceRepository.findByFacilityId(a.id())).thenReturn(List.of(space(a.id(), "TENNIS")));
        when(spaceRepository.findByFacilityId(b.id())).thenReturn(List.of(space(b.id(), "BASKETBALL")));
        when(spaceRepository.findByFacilityId(c.id())).thenReturn(List.of());

        assertEquals(List.of(a), service.getFacilities(null, null, "TENNIS", null, null));
    }

    @Test
    void testFacilitiesLimitOffsetAndCount() {
        List<Facility> facilities = mockFacilities();

        assertEquals(List.of(facilities.get(1)), service.getFacilities(null, null, null, 1, 1));
        assertEquals(facilities, service.getFacilities(null, null, null, 100, 0));
        assertTrue(service.getFacilities(null, null, null, 1, 10).isEmpty());
        assertEquals(1, service.getFacilities(null, "Kamnik", null, 1, 0).size());
        assertEquals(2L, service.countFacilities(null, "Kamnik", null));
    }

    @Test
    void testFacilitiesInvalidPagination() {
        assertThrows(InvalidInputException.class,
                () -> service.getFacilities(null, null, null, 0, 0));
        assertThrows(InvalidInputException.class,
                () -> service.getFacilities(null, null, null, 101, 0));
        assertThrows(InvalidInputException.class,
                () -> service.getFacilities(null, null, null, 20, -1));
    }

    @Test
    void testFacilitiesInvalidFilters() {
        assertThrows(InvalidInputException.class,
                () -> service.getFacilities("", null, null, null, null));
        assertThrows(InvalidInputException.class,
                () -> service.getFacilities(null, null, "tennis", null, null));
    }

}
