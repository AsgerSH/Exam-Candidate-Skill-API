package app.daos.impl;

import app.daos.IDAO;
import app.dtos.SkillDTO;
import app.entities.Candidate;
import app.entities.Skill;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SkillDAO implements IDAO<SkillDTO, Integer> {
    private static SkillDAO instance;
    private static EntityManagerFactory emf;

    public static SkillDAO getInstance(EntityManagerFactory _emf) {
        if (instance == null) { emf = _emf; instance = new SkillDAO(); }
        return instance;
    }

    @Override
    public SkillDTO read(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            Skill t = em.find(Skill.class, id);
            return t == null ? null : new SkillDTO(t);
        }
    }

    @Override
    public List<SkillDTO> readAll() {
        try (EntityManager em = emf.createEntityManager()) {
            TypedQuery<Skill> q = em.createQuery("SELECT t FROM Skill t", Skill.class);
            return SkillDTO.toDTOList(q.getResultList());
        }
    }

    @Override
    public SkillDTO create(SkillDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Skill t = dto.toEntity();
            em.persist(t);
            em.getTransaction().commit();
            return new SkillDTO(t);
        }
    }

    @Override
    public SkillDTO update(Integer id, SkillDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Skill existing = em.find(Skill.class, id);
            if (existing == null) { em.getTransaction().rollback(); return null; }

            Skill u = dto.toEntity();
            if (dto.getTripName()!=null) existing.setName(u.getName());
            if (dto.getCategory()!=null) existing.setCategory(u.getCategory());
            if (dto.getPrice()!=null)    existing.setPrice(u.getPrice());
            if (dto.getLatitude()!=null) existing.setLatitude(u.getLatitude());
            if (dto.getLongitude()!=null)existing.setLongitude(u.getLongitude());

            em.merge(existing);
            em.getTransaction().commit();
            return new SkillDTO(existing);
        }
    }

    @Override
    public void delete(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Skill t = em.find(Skill.class, id);
            if (t != null) {
                for (Candidate g : t.getCandidates()) g.getSkills().remove(t);
                t.getCandidates().clear();
                em.remove(t);
            }
            em.getTransaction().commit();
        }
    }

    public void linkGuideToTrip(Integer tripId, Integer guideId) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Skill t = em.find(Skill.class, tripId);
            Candidate g = em.find(Candidate.class, guideId);
            if (t == null || g == null) { em.getTransaction().rollback(); return; }
            t.getCandidates().add(g);
            g.getSkills().add(t);
            em.merge(t);
            em.getTransaction().commit();
        }
    }

    @Override
    public boolean validatePrimaryKey(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.find(Skill.class, id) != null;
        }
    }
}
