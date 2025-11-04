package app.dtos;

import app.entities.Skill;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.util.List;

@NoArgsConstructor @Getter @Setter @ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class SkillDTO {
    private Integer tripId;
    private String tripName;
    private String category;
    private Double price;
    private Double latitude;
    private Double longitude;

    public SkillDTO(Skill t) {
        this.tripId = t.getId();
        this.tripName = t.getName();
        this.category = t.getCategory();
        this.price = t.getPrice();
        this.latitude = t.getLatitude();
        this.longitude = t.getLongitude();
    }

    public Skill toEntity() {
        Skill t = new Skill();
        t.setId(this.tripId);
        t.setName(this.tripName);
        t.setCategory(this.category);
        t.setPrice(this.price != null ? this.price : 0.0);
        t.setLatitude(this.latitude);
        t.setLongitude(this.longitude);
        return t;
    }

    public static List<SkillDTO> toDTOList(List<Skill> list) {
        return list.stream().map(SkillDTO::new).toList();
    }
}
