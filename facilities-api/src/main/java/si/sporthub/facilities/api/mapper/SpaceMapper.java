package si.sporthub.facilities.api.mapper;
import org.openapitools.model.SpaceRequest;
import org.openapitools.model.UpdateSpaceRequest;
import si.sporthub.facilities.model.Space;
import si.sporthub.facilities.model.OpeningHours;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;
import java.util.stream.Collectors;

public class SpaceMapper {

    public static Space toModel(SpaceRequest request) {
        return new Space(
                null,
                null,
                request.getName(),
                request.getSport(),
                request.getIndoor(),
                request.getCapacity(),
                request.getPricePerHour(),
                openingHoursToModel(request.getOpeningHours()),
                request.getSlotDurationMinutes(),
                request.getDescription()
        );
    }
    public static Space toModel(UpdateSpaceRequest request) {
        return new Space(
                null,
                null,
                request.getName(),
                request.getSport(),
                request.getIndoor(),
                request.getCapacity(),
                request.getPricePerHour(),
                openingHoursToModel(request.getOpeningHours()),
                request.getSlotDurationMinutes(),
                request.getDescription()
        );
    }
    public static org.openapitools.model.Space toDto(Space space) {
        return new org.openapitools.model.Space()
                .id(space.id())
                .facilityId(space.facilityId())
                .name(space.name())
                .sport(space.sport())
                .indoor(space.indoor())
                .capacity(space.capacity())
                .pricePerHour(space.price())
                .openingHours(openingHoursToDto(space.openingHours()))
                .slotDurationMinutes(space.slotDuration())
                .description(space.description());
    }

    private static Set<OpeningHours> openingHoursToModel(
            Set<org.openapitools.model.OpeningHours> openingHours) {
        if (openingHours == null) {
            return null;
        }
        return openingHours.stream()
                .map(hours -> new OpeningHours(
                        DayOfWeek.valueOf(hours.getDayOfWeek().toString()),
                        LocalTime.parse(hours.getOpeningTime()),
                        LocalTime.parse(hours.getClosingTime())
                ))
                .collect(Collectors.toSet());
    }

    private static Set<org.openapitools.model.OpeningHours> openingHoursToDto(
            Set<OpeningHours> openingHours) {
        if (openingHours == null) {
            return null;
        }
        return openingHours.stream()
                .map(hours -> new org.openapitools.model.OpeningHours()
                        .dayOfWeek(org.openapitools.model.OpeningHours.DayOfWeekEnum.fromValue(hours.day().name()))
                        .openingTime(hours.openingTime().toString())
                        .closingTime(hours.closingTime().toString()))
                .collect(Collectors.toSet());
    }
}