package si.sporthub.facilities.api.mapper;
import org.openapitools.model.FacilityRequest;
import org.openapitools.model.UpdateFacilityRequest;
import si.sporthub.facilities.model.Facility;

public class FacilityMapper {

    public static Facility toModel(FacilityRequest request) {
        return new Facility(
                null,
                null,
                request.getName(),
                request.getAddress(),
                request.getCity(),
                request.getPhoneNumber(),
                request.getEmail(),
                request.getDescription()
        );
    }

    public static Facility toModel(UpdateFacilityRequest request) {
        return new Facility(
                null,
                null,
                request.getName(),
                request.getAddress(),
                request.getCity(),
                request.getPhoneNumber(),
                request.getEmail(),
                request.getDescription()
        );
    }

    public static org.openapitools.model.Facility toDto(Facility facility) {
        return new org.openapitools.model.Facility()
                .id(facility.id())
                .managerId(facility.managerId())
                .name(facility.name())
                .address(facility.address())
                .city(facility.city())
                .phoneNumber(facility.phoneNumber())
                .email(facility.email())
                .description(facility.description());
    }
}