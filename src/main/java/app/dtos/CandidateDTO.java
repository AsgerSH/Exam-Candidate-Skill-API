package app.dtos;

import app.entities.Candidate;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.util.List;

@NoArgsConstructor @Getter @Setter @ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class CandidateDTO {
    private Integer id;
    private String name;
    private Integer phone;
    private String educationBackground;

    public CandidateDTO(Candidate c) {
        this.id = c.getId();
        this.name = c.getName();
        this.phone = c.getPhone();
        this.educationBackground = c.getEducationBackground();
    }

    public Candidate toEntity() {
        Candidate c = new Candidate();
        c.setId(this.id);
        c.setName(this.name);
        c.setPhone(this.phone);
        c.setEducationBackground(this.educationBackground);
        return c;
    }

    public static List<CandidateDTO> toDTOList(List<Candidate> list) {
        return list.stream().map(CandidateDTO::new).toList();
    }
}
