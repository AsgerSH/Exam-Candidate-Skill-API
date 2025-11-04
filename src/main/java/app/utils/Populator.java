package app.utils;

import app.config.HibernateConfig;
import app.entities.Candidate;
import app.entities.Skill;
import app.entities.Category;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

public final class Populator {

    private Populator() { }

    public static void seed(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();


            Skill java = new Skill();
            java.setName("Java");
            java.setCategory(Category.PROG_LANG);
            java.setDescription("General-purpose language for backend.");

            Skill springBoot = new Skill();
            springBoot.setName("Spring Boot");
            springBoot.setCategory(Category.FRAMEWORK);
            springBoot.setDescription("Java framework for REST APIs.");

            Skill postgres = new Skill();
            postgres.setName("PostgreSQL");
            postgres.setCategory(Category.DB);
            postgres.setDescription("Relational database.");

            em.persist(java);
            em.persist(springBoot);
            em.persist(postgres);

            Candidate alice = new Candidate();
            alice.setName("Alice Andersen");
            alice.setPhone(11111111);
            alice.setEducationBackground("BSc CS");

            Candidate bob = new Candidate();
            bob.setName("Bob Berg");
            bob.setPhone(22222222);
            bob.setEducationBackground("AP Graduate");

            em.persist(alice);
            em.persist(bob);

            // Link
            alice.getSkills().add(java);
            alice.getSkills().add(springBoot);
            java.getCandidates().add(alice);
            springBoot.getCandidates().add(alice);

            // Bob: PostgreSQL
            bob.getSkills().add(postgres);
            postgres.getCandidates().add(bob);

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

}
