package app.daos.impl;

import app.daos.IDAO;
import app.dtos.CandidateDTO;
import app.entities.Candidate;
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
        if (instance == null) { emf = _emf; instance = new CandidateDAO(); }
        return instance;
    }

    @Override
    public CandidateDTO read(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            Candidate g = em.find(Candidate.class, id);
            return g == null ? null : new CandidateDTO(g);
        }
    }

    @Override
    public List<CandidateDTO> readAll() {
        try (EntityManager em = emf.createEntityManager()) {
            TypedQuery<Candidate> q = em.createQuery("SELECT g FROM Candidate g", Candidate.class);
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
            if (existing == null) { em.getTransaction().rollback(); return null; }

            Candidate u = dto.toEntity();
            if (dto.getName()!=null) existing.setName(u.getName());
            if (dto.getEmail()!=null) existing.setEmail(u.getEmail());
            if (dto.getPhone()!=null) existing.setPhone(u.getPhone());
            if (dto.getEducationBackground()!=null) existing.setEducationBackground(u.getEducationBackground());

            em.merge(existing);
            em.getTransaction().commit();
            return new CandidateDTO(existing);
        }
    }

    @Override
    public void delete(Integer id) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            Candidate g = em.find(Candidate.class, id);
            if (g != null) {
                g.getSkills().forEach(t -> t.getCandidates().remove(g));
                g.getSkills().clear();
                em.remove(g);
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
}
