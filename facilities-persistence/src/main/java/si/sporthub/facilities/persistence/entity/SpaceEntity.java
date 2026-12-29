package si.sporthub.facilities.persistence.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "spaces")
public class SpaceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "facility_id", nullable = false)
    private UUID facilityId;

    @Column(nullable = false)
    private String name;
    private String sport;
    private Boolean indoor;
    private Integer capacity;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    @ElementCollection
    @CollectionTable(
            name = "space_opening_hours",
            joinColumns = @JoinColumn(name = "space_id")
    )
    private Set<OpeningHoursEmbeddable> openingHours = new HashSet<>();

    @Column(name = "slot_duration")
    private Integer slotDuration;
    private String description;


    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getFacilityId() {
        return facilityId;
    }

    public void setFacilityId(UUID facilityId) {
        this.facilityId = facilityId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSport() {
        return sport;
    }

    public void setSport(String sport) {
        this.sport = sport;
    }

    public Boolean getIndoor() {
        return indoor;
    }

    public void setIndoor(Boolean indoor) {
        this.indoor = indoor;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Set<OpeningHoursEmbeddable> getOpeningHours() {
        return openingHours;
    }

    public void setOpeningHours(Set<OpeningHoursEmbeddable> openingHours) {
        this.openingHours = openingHours;
    }

    public Integer getSlotDuration() {
        return slotDuration;
    }

    public void setSlotDuration(Integer slotDuration) {
        this.slotDuration = slotDuration;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}