package app.controllers.impl;

import app.config.HibernateConfig;
import app.controllers.IController;
import app.daos.impl.CandidateDAO;
import app.dtos.CandidateDTO;
import io.javalin.http.Context;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class CandidateController implements IController<CandidateDTO, Integer> {
    private final CandidateDAO dao;

    public CandidateController() {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        this.dao = CandidateDAO.getInstance(emf);
    }

    @Override
    public void read(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid key").get();
        CandidateDTO dto = dao.read(id);
        if (dto == null) { ctx.status(404); return; }
        ctx.status(200);
        ctx.json(dto, CandidateDTO.class);
    }

    @Override
    public void readAll(Context ctx) {
        List<CandidateDTO> list = dao.readAll();
        ctx.status(200);
        ctx.json(list, CandidateDTO.class);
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
        if (updated == null) { ctx.status(404); return; }
        ctx.res().setStatus(200);
        ctx.json(updated, CandidateDTO.class);
    }

    @Override
    public void delete(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        dao.delete(id);
        ctx.status(204);
    }

    @Override
    public boolean validatePrimaryKey(Integer id) { return dao.validatePrimaryKey(id); }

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
