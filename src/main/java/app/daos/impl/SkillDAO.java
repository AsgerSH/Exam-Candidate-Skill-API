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
            Skill s = em.find(Skill.class, id);
            return s == null ? null : new SkillDTO(s);
        }
    }

    @Override
    public List<SkillDTO> readAll() {
        try (EntityManager em = emf.createEntityManager()) {
            TypedQuery<Skill> q = em.createQuery("SELECT s FROM Skill s", Skill.class);
            return SkillDTO.toDTOList(q.getResultList());
        }
    }

    @Override
    public SkillDTO create(SkillDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Skill s = dto.toEntity();
            em.persist(s);
            em.getTransaction().commit();
            return new SkillDTO(s);
        }
    }

    @Override
    public SkillDTO update(Integer id, SkillDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Skill existing = em.find(Skill.class, id);
            if (existing == null) { em.getTransaction().rollback(); return null; }

            Skill u = dto.toEntity();
            if (dto.getSkillName()!=null) existing.setName(u.getName());
            if (dto.getCategory()!=null) existing.setCategory(u.getCategory());
            if (dto.getDescription()!=null) existing.setDescription(u.getDescription());

            em.merge(existing);
            em.getTransaction().commit();
            return new SkillDTO(existing);
        }
    }

    @Override
    public void delete(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Skill s = em.find(Skill.class, id);
            if (s != null) {
                s.getCandidates().forEach(c -> c.getSkills().remove(s));
                s.getCandidates().clear();
                em.remove(s);
            }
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
