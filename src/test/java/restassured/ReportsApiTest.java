package restassured;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class ReportsApiTest extends BaseApiTest {

    // US-6: reports endpoint returns id, name, and averagePopularity
    @Test
    void topByPopularity_returnsIdNameAndAverage() {
        given()
        .when()
            .get("/reports/candidates/top-by-popularity")
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("candidateId", notNullValue())
            .body("candidateName", notNullValue())
            .body("averagePopularity", instanceOf(Number.class));
    }


    @Test
    void topByPopularity_averageIsPositive() {
        given()
        .when()
            .get("/reports/candidates/top-by-popularity")
        .then()
            .statusCode(200)
            .body("averagePopularity", greaterThan(0f));
    }
}
