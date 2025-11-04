package app.dtos;

import app.entities.Category;
import app.entities.Skill;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.util.List;

@NoArgsConstructor @Getter @Setter @ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class SkillDTO {
    private Integer skillId;
    private String skillName;
    private Category category;
    private String description;

    // US-5 implementations
    private String slug;
    private Integer popularityScore;
    private Integer averageSalary;


    public SkillDTO(Skill s) {
        this.skillId = s.getId();
        this.skillName = s.getName();
        this.category = s.getCategory();
        this.description = s.getDescription();
        this.slug = toSlug(this.skillName);
    }

    // US-5 this method for example does "Spring Boot" -> "spring-boot" so we can use in checks
    private static String toSlug(String name) {
        return name == null ? null
                : name.trim().toLowerCase().replaceAll("\\s+", "-");
    }

    public Skill toEntity() {
        Skill s = new Skill();
        s.setId(this.skillId);
        s.setName(this.skillName);
        s.setCategory(this.category);
        s.setDescription(this.description);
        return s;
    }

    public static List<SkillDTO> toDTOList(List<Skill> list) {
        return list.stream().map(SkillDTO::new).toList();
    }
}
