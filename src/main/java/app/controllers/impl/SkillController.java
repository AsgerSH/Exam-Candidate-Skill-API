package app.controllers.impl;

import app.config.HibernateConfig;
import app.controllers.IController;
import app.daos.impl.SkillDAO;
import app.dtos.SkillDTO;
import io.javalin.http.Context;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class SkillController implements IController<SkillDTO, Integer> {
    private final SkillDAO dao;

    public SkillController() {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        this.dao = SkillDAO.getInstance(emf);
    }

    @Override
    public void read(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid key").get();
        SkillDTO dto = dao.read(id);
        if (dto == null) { ctx.status(404); return; }
        ctx.res().setStatus(200);
        ctx.json(dto, SkillDTO.class);
    }

    @Override
    public void readAll(Context ctx) {
        List<SkillDTO> list = dao.readAll();
        ctx.res().setStatus(200);
        ctx.json(list, SkillDTO.class);
    }

    @Override
    public void create(Context ctx) {
        SkillDTO body = validateEntity(ctx);
        SkillDTO created = dao.create(body);
        ctx.res().setStatus(201);
        ctx.json(created, SkillDTO.class);
    }

    @Override
    public void update(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        SkillDTO updated = dao.update(id, validateEntity(ctx));
        if (updated == null) { ctx.status(404); return; }
        ctx.res().setStatus(200);
        ctx.json(updated, SkillDTO.class);
    }

    @Override
    public void delete(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        dao.delete(id);
        ctx.res().setStatus(204);
    }

    @Override
    public boolean validatePrimaryKey(Integer id) { return dao.validatePrimaryKey(id); }

    @Override
    public SkillDTO validateEntity(Context ctx) {
        return ctx.bodyValidator(SkillDTO.class)
            .check(t -> t.getSkillName() != null && !t.getSkillName().isBlank(), "Skill name must be set")
            .get();
    }

    // Link: PUT /trips/{tripId}/guides/{guideId}
    public void linkGuide(Context ctx) {
        int tripId = ctx.pathParamAsClass("tripId", Integer.class).check(this::validatePrimaryKey, "Invalid trip id").get();
        int guideId = ctx.pathParamAsClass("guideId", Integer.class).get();
        dao.linkGuideToTrip(tripId, guideId);
        ctx.res().setStatus(204);
    }
}
