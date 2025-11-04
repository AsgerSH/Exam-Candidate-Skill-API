package restassured;

import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(OrderAnnotation.class)
public class CandidateApiTest extends BaseApiTest {


    @Order(0)
    @Test
    void createCandidate_unauthorized_should401() {
        given()
                .contentType(ContentType.JSON)
                .body(java.util.Map.of(
                        "name", "NoAuth",
                        "phone", 123,
                        "educationBackground", "N/A"
                ))
                .when()
                .post("/candidates")
                .then()
                .statusCode(401);
    }


    // US-3: GET /candidates returns an array
    @Order(1)
    @Test
    void getAllCandidates_shouldPass() {
        given()
                .when()
                .get("/candidates")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("size()", greaterThanOrEqualTo(0));
    }

    // US-3 + US-5: GET /candidates/{id} includes skills and enrichment
    @Order(2)
    @Test
    void getCandidateById_includesSkillsAndStats() {
        given()
                .when()
                .get("/candidates/{id}", 1)
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(1))
                .body("skills.size()", greaterThan(0))
                .body("skills.popularityScore", hasItem(instanceOf(Number.class)))
                .body("skills.averageSalary",  hasItem(instanceOf(Number.class)));
    }

    // US-4: filter by category
    @Order(3)
    @Test
    void filterByCategory_progLang_returnsCandidate() {
        given()
                .when()
                .get("/candidates?category=PROG_LANG")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("size()", greaterThan(0))
                .body("skills.category", hasItem(hasItem("PROG_LANG")));
    }

    @Order(4)
    @Test
    void filterByCategory_shouldGetError() {
        given()
                .when()
                .get("/candidates?category=Java") // not an enum value
                .then()
                .statusCode(400)
                .body("error", containsString("Unknown category"))
                .body("valid.size()", greaterThan(0));
    }

    // US-3: create -> update -> delete flow (ADMIN)
    @Order(5)
    @Test
    void createUpdateDeleteCandidate_flow_admin() {
        String token = loginAsAdmin();

        // Create
        Integer id =
                given()
                        .header("Authorization", "Bearer " + token)
                        .contentType(ContentType.JSON)
                        .body("""
                  { "name":"Test User", "phone":99999999, "educationBackground":"TestEdu" }
                  """)
                        .when()
                        .post("/candidates")
                        .then()
                        .statusCode(201)
                        .contentType(ContentType.JSON)
                        .body("id", notNullValue())
                        .extract().path("id");

        // Update
        given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body("{\"name\":\"Test User Updated\"}")
                .when()
                .put("/candidates/{id}", id)
                .then()
                .statusCode(200)
                .body("name", equalTo("Test User Updated"));

        // DELETE
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/candidates/{id}", id)
                .then()
                .statusCode(204);

        // GET after delete -> forventer 404
        given()
                .when()
                .get("/candidates/{id}", id)
                .then()
                .statusCode(404);
    }

    // US-3: link skill to candidate (ADMIN) and then we verifi it
    @Order(6)
    @Test
    void linkSkillToCandidate() {
        String token = loginAsAdmin();

        // Create test candidate
        Integer candidateId =
                given()
                        .header("Authorization", "Bearer " + token)
                        .contentType(ContentType.JSON)
                        .body("""
                  { "name":"Link Target", "phone":77777777, "educationBackground":"N/A" }
                  """)
                        .when()
                        .post("/candidates")
                        .then()
                        .statusCode(201)
                        .extract().path("id");

        // Link known skill from populator
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .put("/candidates/{candidateId}/skills/{skillId}", candidateId, 1)
                .then()
                .statusCode(204);

        // Verify the candidate now lists that skill
        given()
                .when()
                .get("/candidates/{id}", candidateId)
                .then()
                .statusCode(200)
                .body("skills.skillId", hasItem(1));
    }
}
