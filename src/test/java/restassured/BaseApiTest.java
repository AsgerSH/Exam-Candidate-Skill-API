package restassured;

import app.config.ApplicationConfig;
import app.config.HibernateConfig;
import app.security.utils.SecuritySeeder;
import app.utils.Populator;
import io.javalin.Javalin;
import io.restassured.RestAssured;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;

import static io.restassured.RestAssured.given;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class BaseApiTest {
    protected Javalin app;

    @BeforeAll
    void boot() {
        HibernateConfig.setTest(true);

        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        Populator.seed(emf);
        SecuritySeeder.seedDefaults(emf);

        app = ApplicationConfig.startServer(0);

        RestAssured.baseURI = "http://localhost";
        RestAssured.port = app.port();
        RestAssured.basePath = "/api";
    }

    @AfterAll
    void tearDown() {
        if (app != null) ApplicationConfig.stopServer(app);
    }

    protected String loginAsAdmin() {
        return
                given()
                        .contentType("application/json")
                        .body("""
                                {
                                  "username": "admin",
                                  "password": "test123"
                                }
                                """)
                        .when()
                        .post("/auth/login")
                        .then()
                        .statusCode(200)
                        .extract()
                        .path("token");
    }
}
