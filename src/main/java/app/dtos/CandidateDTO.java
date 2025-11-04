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

    public CandidateDTO(Candidate g) {
        this.id = g.getId();
        this.name = g.getName();
        this.phone = g.getPhone();
        this.educationBackground = g.getEducationBackground();
    }

    public Candidate toEntity() {
        Candidate g = new Candidate();
        g.setId(this.id);
        g.setName(this.name);
        g.setEmail(this.email);
        g.setPhone(this.phone);
        g.setEducationBackground(this.educationBackground);
        return g;
    }

    public static List<CandidateDTO> toDTOList(List<Candidate> list) {
        return list.stream().map(CandidateDTO::new).toList();
    }
}
