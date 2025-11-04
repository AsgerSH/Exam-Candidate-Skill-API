package app.daos.impl;

import app.daos.IDAO;
import app.dtos.CandidateDTO;
import app.entities.Candidate;
import app.entities.Category;
import app.entities.Skill;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CandidateDAO implements IDAO<CandidateDTO, Integer> {
    private static CandidateDAO instance;
    private static EntityManagerFactory emf;

    public static CandidateDAO getInstance(EntityManagerFactory _emf) {
        if (instance == null) {
            emf = _emf;
            instance = new CandidateDAO();
        }
        return instance;
    }

    // US-3 Updated so GET /candidates/{id} returns candidate details including skills. (Also changde DTO)
    @Override
    public CandidateDTO read(Integer id) {
        try (var em = emf.createEntityManager()) {
            var q = em.createQuery(
                    "SELECT c FROM Candidate c LEFT JOIN FETCH c.skills WHERE c.id = :id",
                    Candidate.class
            );
            q.setParameter("id", id);
            Candidate c = q.getResultStream().findFirst().orElse(null);
            return c == null ? null : new CandidateDTO(c);
        }
    }

    @Override
    public List<CandidateDTO> readAll() {
        try (EntityManager em = emf.createEntityManager()) {
            TypedQuery<Candidate> q = em.createQuery("SELECT c FROM Candidate c", Candidate.class);
            return CandidateDTO.toDTOList(q.getResultList());
        }
    }

    @Override
    public CandidateDTO create(CandidateDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Candidate g = dto.toEntity();
            em.persist(g);
            em.getTransaction().commit();
            return new CandidateDTO(g);
        }
    }

    @Override
    public CandidateDTO update(Integer id, CandidateDTO dto) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            Candidate existing = em.find(Candidate.class, id);
            if (existing == null) {
                em.getTransaction().rollback();
                return null;
            }

            Candidate u = dto.toEntity();
            if (dto.getName() != null) existing.setName(u.getName());
            if (dto.getPhone() != null) existing.setPhone(u.getPhone());
            if (dto.getEducationBackground() != null) existing.setEducationBackground(u.getEducationBackground());

            em.merge(existing);
            em.getTransaction().commit();
            return new CandidateDTO(existing);
        }
    }

    @Override
    public void delete(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Candidate c = em.find(Candidate.class, id);
            if (c != null) {
                c.getSkills().forEach(s -> s.getCandidates().remove(c));
                c.getSkills().clear();
                em.remove(c);
            }
            em.getTransaction().commit();
        }
    }

    @Override
    public boolean validatePrimaryKey(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            return em.find(Candidate.class, id) != null;
        }
    }

    // US-2 "... allows linking candidates and skills."
    public void linkSkillToCandidate(Integer candidateId, Integer skillId) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Candidate c = em.find(Candidate.class, candidateId);
            Skill s = em.find(Skill.class, skillId);
            if (s == null || c == null) {
                em.getTransaction().rollback();
                return;
            }
            c.getSkills().add(s);
            s.getCandidates().add(c);
            em.merge(c);
            em.getTransaction().commit();
        }
    }

    // US-2 Didn't ask for an unlink, but I feel like it would be nice to have if I use the project later on
    public void unlinkSkillFromCandidate(Integer candidateId, Integer skillId) {
        try (var em = emf.createEntityManager()) {
            var tx = em.getTransaction();
            tx.begin();
            Candidate c = em.find(Candidate.class, candidateId);
            Skill s = em.find(Skill.class, skillId);
            if (c != null && s != null) {
                c.getSkills().remove(s);
                s.getCandidates().remove(c);
            }
            tx.commit();
        }
    }

    // US-4 view and filter candidates by skill category ... can find candidates with specific expertise areas.
    public List<CandidateDTO> readByCategory(Category category) {
        try (EntityManager em = emf.createEntityManager()) {
            var q = em.createQuery("SELECT DISTINCT c FROM Candidate c JOIN c.skills s WHERE s.category = :cat", Candidate.class);
            q.setParameter("cat", category);
            return q.getResultList()
                    .stream()
                    .map(CandidateDTO::new)
                    .toList();
        }
    }

    // US-6 see the candidate with the highest average popularity score
    // Endpoint: GET /reports/candidates/top-by-popularity
    public List<CandidateDTO> readAllWithSkills() {
        try (var em = emf.createEntityManager()) {
            var q = em.createQuery(
                    "SELECT DISTINCT c FROM Candidate c LEFT JOIN FETCH c.skills",
                    Candidate.class
            );
            return q.getResultList().stream().map(CandidateDTO::new).toList();
        }
    }
}

