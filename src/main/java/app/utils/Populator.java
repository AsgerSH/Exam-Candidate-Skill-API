package app.utils;

import app.entities.Candidate;
import app.entities.Skill;
import app.entities.Category;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

public class Populator {

    public static void seed(EntityManagerFactory emf) {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            Skill java = new Skill();
            java.setName("Java");
            java.setCategory(Category.PROG_LANG);
            java.setDescription("General-purpose language");

            Skill springBoot = new Skill();
            springBoot.setName("Spring Boot");
            springBoot.setCategory(Category.FRAMEWORK);
            springBoot.setDescription("Java framework for APIs");

            Skill postgresSql = new Skill();
            postgresSql.setName("PostgreSQL");
            postgresSql.setCategory(Category.DB);
            postgresSql.setDescription("Relational database");

            em.persist(java);
            em.persist(springBoot);
            em.persist(postgresSql);

            Candidate c1 = new Candidate();
            c1.setName("Alice Andersen");
            c1.setPhone(11111111);
            c1.setEducationBackground("BSc CS");
            em.persist(c1);

            Candidate c2 = new Candidate();
            c2.setName("Bob Berg");
            c2.setPhone(22222222);
            c2.setEducationBackground("MSc SE");
            em.persist(c2);

            em.getTransaction().commit();
        }
    }
}
