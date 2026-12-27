package si.sporthub.facilities.services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import si.sporthub.facilities.model.Facility;
import si.sporthub.facilities.model.OpeningHours;
import si.sporthub.facilities.model.Space;
import si.sporthub.facilities.persistence.FacilityRepository;
import si.sporthub.facilities.persistence.SpaceRepository;
import si.sporthub.facilities.services.exception.InvalidInputException;
import si.sporthub.facilities.services.exception.ResourceNotFoundException;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SpaceServiceTest {

    @Mock
    SpaceRepository repository;

    @Mock
    FacilityRepository facilityRepository;

    @InjectMocks
    SpaceService service;

    private static final UUID FACILITY_ID = new UUID(0, 10);
    private static final UUID OTHER_FACILITY_ID = new UUID(0, 20);
    private static final UUID SPACE_ID = new UUID(0, 1);
    private static final BigDecimal PRICE = new BigDecimal("20.00");
    private static final Set<OpeningHours> HOURS = Set.of(
            new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(20, 0))
    );

    private static Facility facility(UUID id, String city) {
        return new Facility(id, new UUID(0, 100), "Sportni center", "Ulica 1",
                city, null, null, null);
    }

    private static Space request(String name, String sport, Boolean indoor, Integer capacity,
                                 BigDecimal price, Set<OpeningHours> hours, Integer duration,
                                 String description) {
        return new Space(null, null, name, sport, indoor, capacity, price, hours, duration, description);
    }

    private static Space validRequest() {
        return request("Tenisko igrisce", "TENNIS", false, 4, PRICE, HOURS, 60, "Zunanje igrisce");
    }

    private static Space withFacility(Space space) {
        return new Space(null, FACILITY_ID, space.name(), space.sport(), space.indoor(),
                space.capacity(), space.price(), space.openingHours(), space.slotDuration(),
                space.description());
    }

    private static Space saved(Space space) {
        return new Space(SPACE_ID, FACILITY_ID, space.name(), space.sport(), space.indoor(),
                space.capacity(), space.price(), space.openingHours(), space.slotDuration(),
                space.description());
    }

    private void mockExistingFacility() {
        when(facilityRepository.findById(FACILITY_ID))
                .thenReturn(Optional.of(facility(FACILITY_ID, "Kamnik")));
    }



    @Test
    void testCreateSpace() {
        Space input = validRequest();
        Space expected = saved(input);
        mockExistingFacility();
        when(repository.create(withFacility(input))).thenReturn(expected);

        Space result = service.createSpace(FACILITY_ID, input);

        assertEquals(expected, result);
        assertEquals(FACILITY_ID, result.facilityId());
        verify(facilityRepository).findById(FACILITY_ID);
        verify(repository).create(withFacility(input));
    }

    @Test
    void testCreateSpaceFacilityNotFound() {
        when(facilityRepository.findById(FACILITY_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.createSpace(FACILITY_ID, validRequest()));
        verifyNoInteractions(repository);
    }

    @Test
    void testCreateSpaceWithEmptyOpeningHours() {
        Space input = request("Space", "TENNIS", true, 4, PRICE, Set.of(), 60, null);
        mockExistingFacility();
        when(repository.create(withFacility(input))).thenReturn(saved(input));

        Space result = service.createSpace(FACILITY_ID, input);

        assertTrue(result.openingHours().isEmpty());
        verify(repository).create(withFacility(input));
    }

    @Test
    void testCreateSpaceInvalidNameOrSport() {
        mockExistingFacility();
        Space invalidName = request("", "TENNIS", false, 4, PRICE, HOURS, 60, null);
        Space invalidSport = request("Space", "tennis", false, 4, PRICE, HOURS, 60, null);

        assertThrows(InvalidInputException.class, () -> service.createSpace(FACILITY_ID, invalidName));
        assertThrows(InvalidInputException.class, () -> service.createSpace(FACILITY_ID, invalidSport));
        verify(repository, never()).create(any(Space.class));
    }

    @Test
    void testCreateSpaceInvalidCapacityOrIndoor() {
        mockExistingFacility();
        Space invalidCapacity = request("Space", "TENNIS", false, 0, PRICE, HOURS, 60, null);
        Space missingIndoor = request("Space", "TENNIS", null, 4, PRICE, HOURS, 60, null);

        assertThrows(InvalidInputException.class, () -> service.createSpace(FACILITY_ID, invalidCapacity));
        assertThrows(InvalidInputException.class, () -> service.createSpace(FACILITY_ID, missingIndoor));
        verify(repository, never()).create(any(Space.class));
    }

    @Test
    void testCreateSpaceInvalidPrice() {
        mockExistingFacility();
        Space negativePrice = request("Space", "TENNIS", false, 4,
                new BigDecimal("-1"), HOURS, 60, null);
        Space invalidPrecision = request("Space", "TENNIS", false, 4,
                new BigDecimal("10.001"), HOURS, 60, null);

        assertThrows(InvalidInputException.class, () -> service.createSpace(FACILITY_ID, negativePrice));
        assertThrows(InvalidInputException.class, () -> service.createSpace(FACILITY_ID, invalidPrecision));
        verify(repository, never()).create(any(Space.class));
    }

    @Test
    void testCreateSpaceInvalidSlotDuration() {
        mockExistingFacility();
        Space input = request("Space", "TENNIS", false, 4, PRICE, HOURS, 0, null);

        assertThrows(InvalidInputException.class, () -> service.createSpace(FACILITY_ID, input));
        verify(repository, never()).create(any(Space.class));
    }

    @Test
    void testCreateSpaceInvalidOpeningHours() {
        mockExistingFacility();
        Set<OpeningHours> hours = Set.of(
                new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(20, 0), LocalTime.of(8, 0))
        );
        Space invalid = request("Space", "TENNIS", false, 4, PRICE, hours, 60, null);
        Space missing = request("Space", "TENNIS", false, 4, PRICE, null, 60, null);

        assertThrows(InvalidInputException.class, () -> service.createSpace(FACILITY_ID, invalid));
        assertThrows(InvalidInputException.class, () -> service.createSpace(FACILITY_ID, missing));
        verify(repository, never()).create(any(Space.class));
    }

    @Test
    void testCreateSpaceDuplicateOpeningDay() {
        mockExistingFacility();
        Set<OpeningHours> hours = Set.of(
                new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(12, 0)),
                new OpeningHours(DayOfWeek.MONDAY, LocalTime.of(14, 0), LocalTime.of(20, 0))
        );
        Space input = request("Space", "TENNIS", false, 4, PRICE, hours, 60, null);

        assertThrows(InvalidInputException.class, () -> service.createSpace(FACILITY_ID, input));
        verify(repository, never()).create(any(Space.class));
    }

    @Test
    void testGetSpace() {
        Space space = saved(validRequest());
        when(repository.findById(SPACE_ID)).thenReturn(Optional.of(space));

        assertEquals(space, service.getSpace(SPACE_ID));
        verify(repository).findById(SPACE_ID);
    }

    @Test
    void testGetSpaceNotFound() {
        when(repository.findById(SPACE_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.getSpace(SPACE_ID));
        verify(repository).findById(SPACE_ID);
    }

    @Test
    void testUpdateAllSpaceFields() {
        Space changes = request("New space", "BASKETBALL", true, 10, new BigDecimal("35.50"),
                Set.of(new OpeningHours(DayOfWeek.TUESDAY, LocalTime.of(9, 0), LocalTime.of(21, 0))),
                30, "New description");
        Space expected = saved(changes);
        when(repository.findById(SPACE_ID)).thenReturn(Optional.of(saved(validRequest())));
        when(repository.update(expected)).thenReturn(true);

        assertEquals(expected, service.updateSpace(SPACE_ID, changes));
        verify(repository).update(expected);
    }

    @Test
    void testUpdateSpaceOnlyPrice() {
        Space before = saved(validRequest());
        BigDecimal newPrice = new BigDecimal("25.50");
        Space changes = request(null, null, null, null, newPrice, null, null, null);
        Space expected = new Space(SPACE_ID, FACILITY_ID, before.name(), before.sport(),
                before.indoor(), before.capacity(), newPrice, before.openingHours(),
                before.slotDuration(), before.description());
        when(repository.findById(SPACE_ID)).thenReturn(Optional.of(before));
        when(repository.update(expected)).thenReturn(true);

        Space result = service.updateSpace(SPACE_ID, changes);

        assertEquals(expected, result);
        assertEquals(HOURS, result.openingHours());
        verify(repository).update(expected);
    }

    @Test
    void testUpdateSpaceClearsOpeningHours() {
        Space before = saved(validRequest());
        Space changes = request(null, null, null, null, null, Set.of(), null, null);
        Space expected = new Space(SPACE_ID, FACILITY_ID, before.name(), before.sport(),
                before.indoor(), before.capacity(), before.price(), Set.of(),
                before.slotDuration(), before.description());
        when(repository.findById(SPACE_ID)).thenReturn(Optional.of(before));
        when(repository.update(expected)).thenReturn(true);

        Space result = service.updateSpace(SPACE_ID, changes);

        assertEquals(expected, result);
        assertTrue(result.openingHours().isEmpty());
        verify(repository).update(expected);
    }

    @Test
    void testUpdateSpaceEmptyRequest() {
        when(repository.findById(SPACE_ID)).thenReturn(Optional.of(saved(validRequest())));

        assertThrows(InvalidInputException.class,
                () -> service.updateSpace(SPACE_ID, request(null, null, null, null, null, null, null, null)));
        verify(repository, never()).update(any());
    }

    @Test
    void testUpdateSpaceInvalidPrice() {
        when(repository.findById(SPACE_ID)).thenReturn(Optional.of(saved(validRequest())));

        assertThrows(InvalidInputException.class,
                () -> service.updateSpace(SPACE_ID, request(null, null, null, null,
                        new BigDecimal("-1"), null, null, null)));
        verify(repository, never()).update(any());
    }

    @Test
    void testUpdateSpaceNotFound() {
        when(repository.findById(SPACE_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.updateSpace(SPACE_ID, request("New name", null, null, null, null, null, null, null)));
        verify(repository, never()).update(any());
    }

    @Test
    void testDeleteSpace() {
        when(repository.delete(SPACE_ID)).thenReturn(true);

        service.deleteSpace(SPACE_ID);
        verify(repository).delete(SPACE_ID);
    }

    @Test
    void testDeleteSpaceNotFound() {
        when(repository.delete(SPACE_ID)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.deleteSpace(SPACE_ID));
        verify(repository).delete(SPACE_ID);
    }

    // Test data for filtering and sorting.
    private final Space tennisA = new Space(new UUID(0, 1), FACILITY_ID, "Tennis A",
            "TENNIS", true, 4, new BigDecimal("20.00"), HOURS, 60, null);
    private final Space hallB = new Space(new UUID(0, 2), OTHER_FACILITY_ID, "Hall B",
            "BASKETBALL", false, 10, new BigDecimal("10.00"), HOURS, 30, null);
    private final Space tennisC = new Space(new UUID(0, 3), FACILITY_ID, "Tennis C",
            "TENNIS", false, 2, new BigDecimal("30.00"), HOURS, 60, null);

    private void mockSpaces() {
        when(repository.findAll()).thenReturn(List.of(tennisC, tennisA, hallB));
    }

    @Test
    void testFilterSpacesByNameSportAndIndoor() {
        mockSpaces();

        assertEquals(List.of(tennisA, tennisC),
                service.getSpaces("TENNIS", null, null, null, null, null, null, null, null, null, null, null));
        assertEquals(List.of(hallB),
                service.getSpaces(null, null, "BASKETBALL", null, null, null, null, null, null, null, null, null));
        assertEquals(List.of(tennisA),
                service.getSpaces(null, null, null, true, null, null, null, null, null, null, null, null));
    }

    @Test
    void testFilterSpacesByCity() {
        mockSpaces();
        mockExistingFacility();
        when(facilityRepository.findById(OTHER_FACILITY_ID))
                .thenReturn(Optional.of(facility(OTHER_FACILITY_ID, "Ljubljana")));

        assertEquals(List.of(tennisA, tennisC),
                service.getSpaces(null, "kAmNiK", null, null, null, null, null, null, null, null, null, null));
        assertTrue(service.getSpaces(null, "Kam", null, null, null, null, null, null,
                null, null, null, null).isEmpty());
    }

    @Test
    void testFilterSpacesByPriceCapacityAndDuration() {
        mockSpaces();

        assertEquals(List.of(tennisA, tennisC),
                service.getSpaces(null, null, null, null, PRICE, null, null, null, null, null, null, null));
        assertEquals(List.of(hallB, tennisA),
                service.getSpaces(null, null, null, null, null, PRICE, null, null, null, null, null, null));
        assertEquals(List.of(hallB, tennisA),
                service.getSpaces(null, null, null, null, null, null, 4, null, null, null, null, null));
        assertEquals(List.of(hallB),
                service.getSpaces(null, null, null, null, null, null, null, 30, null, null, null, null));
    }

    @Test
    void testSortSpacesByNamePriceAndCapacity() {
        mockSpaces();

        assertEquals(List.of(hallB, tennisA, tennisC),
                service.getSpaces(null, null, null, null, null, null, null, null, null, null, null, null));
        assertEquals(List.of(hallB, tennisA, tennisC),
                service.getSpaces(null, null, null, null, null, null, null, null, "price", "ASC", null, null));
        assertEquals(List.of(tennisC, tennisA, hallB),
                service.getSpaces(null, null, null, null, null, null, null, null, "price", "DESC", null, null));
        assertEquals(List.of(tennisC, tennisA, hallB),
                service.getSpaces(null, null, null, null, null, null, null, null, "capacity", "ASC", null, null));
    }

    @Test
    void testSpacesLimitOffsetAndCount() {
        mockSpaces();

        assertEquals(List.of(tennisA),
                service.getSpaces(null, null, null, null, null, null, null, null, "price", "DESC", 1, 1));
        assertEquals(List.of(hallB, tennisA, tennisC),
                service.getSpaces(null, null, null, null, null, null, null, null, null, null, 100, 0));
        assertTrue(service.getSpaces(null, null, null, null, null, null, null, null, null, null, 1, 10).isEmpty());
        assertEquals(1, service.getSpaces(null, null, "TENNIS", null, null, null, null, null,
                null, null, 1, 0).size());
        assertEquals(2L, service.countSpaces(null, null, "TENNIS", null, null, null, null, null));
    }

    @Test
    void testGetSpacesByFacilityWithFiltersAndSorting() {
        mockExistingFacility();
        when(repository.findByFacilityId(FACILITY_ID)).thenReturn(List.of(tennisA, tennisC));

        assertEquals(List.of(tennisC),
                service.getSpacesByFacility(FACILITY_ID, "tennis", "TENNIS", null, PRICE,
                        null, null, 60, "price", "DESC", 1, 0));
        assertEquals(2L,
                service.countSpacesByFacility(FACILITY_ID, "tennis", "TENNIS", null, PRICE, null, null, 60));
        assertEquals(List.of(tennisA),
                service.getSpacesByFacility(FACILITY_ID, "tennis", "TENNIS", null, PRICE,
                        null, null, 60, "price", "DESC", 1, 1));
    }

    @Test
    void testGetSpacesByFacilityWithoutSpaces() {
        mockExistingFacility();
        when(repository.findByFacilityId(FACILITY_ID)).thenReturn(List.of());

        assertTrue(service.getSpacesByFacility(FACILITY_ID, null, null, null,
                null, null, null, null, null, null, null, null).isEmpty());
        assertEquals(0L, service.countSpacesByFacility(FACILITY_ID, null, null, null, null, null, null, null));
    }

    @Test
    void testGetSpacesByFacilityNotFound() {
        when(facilityRepository.findById(FACILITY_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.getSpacesByFacility(FACILITY_ID, null, null, null,
                        null, null, null, null, null, null, null, null));
        assertThrows(ResourceNotFoundException.class,
                () -> service.countSpacesByFacility(FACILITY_ID, null, null, null, null, null, null, null));
        verifyNoInteractions(repository);
    }

    @Test
    void testSpacesInvalidPagination() {
        assertThrows(InvalidInputException.class,
                () -> service.getSpaces(null, null, null, null, null, null, null, null, null, null, 0, 0));
        assertThrows(InvalidInputException.class,
                () -> service.getSpaces(null, null, null, null, null, null, null, null, null, null, 101, 0));
        assertThrows(InvalidInputException.class,
                () -> service.getSpaces(null, null, null, null, null, null, null, null, null, null, 20, -1));
    }

    @Test
    void testSpacesInvalidFiltersAndSorting() {
        when(repository.findAll()).thenReturn(List.of());

        assertThrows(InvalidInputException.class,
                () -> service.getSpaces(null, null, "tennis", null, null, null, null, null, null, null, null, null));
        assertThrows(InvalidInputException.class,
                () -> service.getSpaces(null, null, null, null, PRICE, BigDecimal.TEN, null, null, null, null, null, null));
        assertThrows(InvalidInputException.class,
                () -> service.getSpaces(null, null, null, null, null, null, null, null, "price", "DOWN", null, null));
    }

}
