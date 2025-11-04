package app.utils;

import app.entities.Candidate;
import app.entities.Skill;
import app.entities.SkillCategory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.HashSet;

public class Populator {

    public static void seed(EntityManagerFactory emf) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            // --- Skills (persistér først, så de er managed før vi linker fra Candidate) ---
            Skill sJava = new Skill();
            sJava.setName("Java");
            sJava.setSlug("java");
            sJava.setCategory(SkillCategory.PROG_LANG);
            sJava.setDescription("General-purpose language");

            Skill sSpring = new Skill();
            sSpring.setName("Spring Boot");
            sSpring.setSlug("spring-boot");
            sSpring.setCategory(SkillCategory.FRAMEWORK);
            sSpring.setDescription("Java framework for APIs");

            Skill sPg = new Skill();
            sPg.setName("PostgreSQL");
            sPg.setSlug("postgresql");
            sPg.setCategory(SkillCategory.DB);
            sPg.setDescription("Relational database");

            em.persist(sJava);
            em.persist(sSpring);
            em.persist(sPg);

            // --- Candidates ---
            Candidate c1 = new Candidate();
            c1.setName("Alice Andersen");
            c1.setPhone("11111111");
            c1.setEducationBackground("BSc CS");
            if (c1.getSkills() == null) c1.setSkills(new HashSet<>());
            c1.getSkills().add(sJava);
            c1.getSkills().add(sSpring);

            Candidate c2 = new Candidate();
            c2.setName("Bob Berg");
            c2.setPhone("22222222");
            c2.setEducationBackground("MSc SE");
            if (c2.getSkills() == null) c2.setSkills(new HashSet<>());
            c2.getSkills().add(sPg);

            em.persist(c1);
            em.persist(c2);

            em.getTransaction().commit();
        }
    }
}
