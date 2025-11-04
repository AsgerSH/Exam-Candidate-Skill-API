package app.controllers.impl;

import app.config.HibernateConfig;
import app.controllers.IController;
import app.daos.impl.CandidateDAO;
import app.dtos.CandidateDTO;
import app.dtos.SkillDTO;
import app.entities.Category;
import app.services.SkillStatsService;
import io.javalin.http.Context;
import jakarta.persistence.EntityManagerFactory;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;

public class CandidateController implements IController<CandidateDTO, Integer> {
    private final CandidateDAO dao;

    public CandidateController() {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        this.dao = CandidateDAO.getInstance(emf);
    }

    @Override
    public void read(Context ctx) {
        // US-5 implementation
        SkillStatsService stats = new SkillStatsService();

        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid key").get();
        CandidateDTO dto = dao.read(id);
        if (dto == null) {
            ctx.status(404);
            return;
        }

        dto = stats.attachSkillStats(dto);

        ctx.status(200);
        ctx.json(dto, CandidateDTO.class);
    }

    // US-4 /candidates?category=DB   OBS - On wrong query, shows a list of all the correct queries
    @Override
    public void readAll(Context ctx) {
        String query = ctx.queryParam("category");

        if (query == null || query.isBlank()) {
            ctx.status(200).json(dao.readAll(), CandidateDTO.class);
            return;
        }

        try {
            Category category = Category.valueOf(query.trim().toUpperCase());
            ctx.status(200).json(dao.readByCategory(category), CandidateDTO.class);
        } catch (IllegalArgumentException e) {
            ctx.status(400).json(Map.of(
                    "error", "Unknown category: " + query,
                    "valid", Arrays.stream(Category.values()).map(Enum::name).toList()
            ));
        }
    }

    @Override
    public void create(Context ctx) {
        CandidateDTO body = validateEntity(ctx);
        CandidateDTO created = dao.create(body);
        ctx.status(201);
        ctx.json(created, CandidateDTO.class);
    }

    @Override
    public void update(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        CandidateDTO updated = dao.update(id, validateEntity(ctx));
        if (updated == null) {
            ctx.status(404);
            return;
        }
        ctx.status(200);
        ctx.json(updated, CandidateDTO.class);
    }

    @Override
    public void delete(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        dao.delete(id);
        ctx.status(204);
    }

    @Override
    public boolean validatePrimaryKey(Integer id) {
        return dao.validatePrimaryKey(id);
    }

    @Override
    public CandidateDTO validateEntity(Context ctx) {
        return ctx.bodyValidator(CandidateDTO.class)
                .check(c -> c.getName() != null && !c.getName().isBlank(), "Candidate name must be set")
                .get();
    }

    // US-3 PUT /candidates/{candidateId}/skills/{skillId} links an existing skill to a candidate.
    public void linkSkill(Context ctx) {
        int candidateId = ctx.pathParamAsClass("candidateId", Integer.class)
                .check(this::validatePrimaryKey, "Not a valid candidate id").get();
        int skillId = ctx.pathParamAsClass("skillId", Integer.class)
                .get();

        dao.linkSkillToCandidate(candidateId, skillId);
        ctx.status(204);
    }
}
