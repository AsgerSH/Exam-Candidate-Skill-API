package app;

import app.config.ApplicationConfig;
import app.config.HibernateConfig;
import app.security.utils.SecuritySeeder;
import app.utils.Populator;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        Populator.seed(emf);
        SecuritySeeder.seedDefaults(emf);
        ApplicationConfig.startServer(7070);

    }
}