package com.invex.evaluation.controller;

import com.invex.evaluation.entity.Employee;
import com.invex.evaluation.repository.EmployeeRepository;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Endpoint integration tests for EmployeeController.
 * Tests all REST endpoints with real HTTP requests.
 * 
 * Security configuration: /employees* requires authentication (policy=authenticated).
 * /q/health*, /q/openapi*, /q/swagger-ui*, and / are accessible without auth (policy=permit).
 */
@QuarkusTest
class EmployeeControllerEndpointTest {

    @Inject
    EmployeeRepository employeeRepository;

    private static final String BASE_PATH = "/employees";

    @BeforeEach
    @Transactional
    void cleanDatabase() {
        // Clean all employees before each test
        employeeRepository.deleteAll();
    }

    @Nested
    @DisplayName("Authentication Tests - /employees* requires auth (no @TestSecurity)")
    class AuthenticationTests {

        @Test
        @DisplayName("POST /employees should return 401 without auth")
        void createEmployee_unauthorized() {
            given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body("""
                    {
                        "firstName": "John",
                        "middleName": "Michael",
                        "paternalLastName": "Doe",
                        "maternalLastName": "Smith",
                        "age": 30,
                        "gender": "Male",
                        "birthDate": "15-05-1994",
                        "position": "Software Engineer"
                    }
                    """)
            .when()
                .post(BASE_PATH)
            .then()
                .statusCode(401);
        }

        @Test
        @DisplayName("GET /employees should return 401 without auth")
        void getAllEmployees_unauthorized() {
            given()
                .accept(ContentType.JSON)
            .when()
                .get(BASE_PATH)
            .then()
                .statusCode(401);
        }

        @Test
        @DisplayName("GET /employees/{id} should return 401 without auth")
        void getEmployeeById_unauthorized() {
            given()
                .accept(ContentType.JSON)
            .when()
                .get(BASE_PATH + "/1")
            .then()
                .statusCode(401);
        }

        @Test
        @DisplayName("PUT /employees/{id} should return 401 without auth")
        void updateEmployee_unauthorized() {
            given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body("{\"firstName\": \"Test\"}")
            .when()
                .put(BASE_PATH + "/1")
            .then()
                .statusCode(401);
        }

        @Test
        @DisplayName("DELETE /employees/{id} should return 401 without auth")
        void deleteEmployee_unauthorized() {
            given()
            .when()
                .delete(BASE_PATH + "/1")
            .then()
                .statusCode(401);
        }

        @Test
        @DisplayName("GET /employees/search should return 401 without auth")
        void searchEmployees_unauthorized() {
            given()
                .accept(ContentType.JSON)
            .when()
                .get(BASE_PATH + "/search?name=john")
            .then()
                .statusCode(401);
        }
    }

    @Nested
    @DisplayName("GET /employees Tests (authenticated)")
    @TestSecurity(user = "admin", roles = {"admin"}, authorizationEnabled = false)
    class GetAllEmployeesTests {

        @Test
        @DisplayName("Should return 200 OK with empty list when no employees")
        void getAllEmployees_emptyList() {
            given()
                .accept(ContentType.JSON)
            .when()
                .get(BASE_PATH)
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("", hasSize(0))
                .header("X-Total-Count", "0");
        }

        @Test
        @DisplayName("Should return 200 OK with pagination headers")
        void getAllEmployees_paginationHeaders() {
            given()
                .accept(ContentType.JSON)
            .when()
                .get(BASE_PATH + "?page=0&size=10")
            .then()
                .statusCode(200)
                .header("X-Total-Count", notNullValue())
                .header("X-Page", "0")
                .header("X-Size", "10");
        }
    }

    @Nested
    @DisplayName("POST /employees Tests (authenticated)")
    @TestSecurity(user = "admin", roles = {"admin"}, authorizationEnabled = false)
    class CreateEmployeeTests {

        private static final String VALID_EMPLOYEE_JSON = """
            {
                "firstName": "John",
                "middleName": "Michael",
                "paternalLastName": "Doe",
                "maternalLastName": "Smith",
                "age": 30,
                "gender": "Male",
                "birthDate": "15-05-1994",
                "position": "Software Engineer"
            }
            """;

        private static final String VALID_EMPLOYEES_ARRAY_JSON = """
            [
                {
                    "firstName": "Jane",
                    "middleName": "Ann",
                    "paternalLastName": "Smith",
                    "maternalLastName": "Johnson",
                    "age": 28,
                    "gender": "Female",
                    "birthDate": "20-08-1996",
                    "position": "Project Manager"
                },
                {
                    "firstName": "Bob",
                    "middleName": "Robert",
                    "paternalLastName": "Wilson",
                    "maternalLastName": "Brown",
                    "age": 35,
                    "gender": "Male",
                    "birthDate": "10-11-1989",
                    "position": "Senior Developer"
                }
            ]
            """;

        @Test
        @DisplayName("Should create single employee and return 201 Created")
        void createEmployee_single() {
            given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(VALID_EMPLOYEE_JSON)
            .when()
                .post(BASE_PATH)
            .then()
                .statusCode(201)
                .contentType(ContentType.JSON)
                .body("id", notNullValue())
                .body("firstName", equalTo("John"))
                .body("paternalLastName", equalTo("Doe"))
                .body("fullName", equalTo("John Michael Doe Smith"))
                .body("active", equalTo(true));
        }

        @Test
        @DisplayName("Should create multiple employees from JSON array and return 201 Created")
        void createEmployee_batch() {
            given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(VALID_EMPLOYEES_ARRAY_JSON)
            .when()
                .post(BASE_PATH)
            .then()
                .statusCode(201)
                .contentType(ContentType.JSON)
                .body("", hasSize(2))
                .body("[0].firstName", equalTo("Jane"))
                .body("[1].firstName", equalTo("Bob"));
        }

        @Test
        @DisplayName("Should return 400 Bad Request for blank firstName")
        void createEmployee_blankFirstName() {
            String invalidJson = """
                {
                    "firstName": "",
                    "middleName": "Michael",
                    "paternalLastName": "Doe",
                    "maternalLastName": "Smith",
                    "age": 30,
                    "gender": "Male",
                    "birthDate": "15-05-1994",
                    "position": "Software Engineer"
                }
                """;

            given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(invalidJson)
            .when()
                .post(BASE_PATH)
            .then()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("error", equalTo("VALIDATION_ERROR"))
                .body("validationErrors.firstName", not(empty()));
        }

        @Test
        @DisplayName("Should return 400 Bad Request for invalid birthDate format")
        void createEmployee_invalidBirthDateFormat() {
            String invalidJson = """
                {
                    "firstName": "John",
                    "middleName": "Michael",
                    "paternalLastName": "Doe",
                    "maternalLastName": "Smith",
                    "age": 30,
                    "gender": "Male",
                    "birthDate": "1994-05-15",
                    "position": "Software Engineer"
                }
                """;

            given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(invalidJson)
            .when()
                .post(BASE_PATH)
            .then()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("error", equalTo("VALIDATION_ERROR"))
                .body("validationErrors.birthDate", not(empty()));
        }

        @Test
        @DisplayName("Should return 400 Bad Request for future birthDate")
        void createEmployee_futureBirthDate() {
            String futureDate = java.time.LocalDate.now().plusDays(1).format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            String invalidJson = """
                {
                    "firstName": "John",
                    "middleName": "Michael",
                    "paternalLastName": "Doe",
                    "maternalLastName": "Smith",
                    "age": 30,
                    "gender": "Male",
                    "birthDate": "%s",
                    "position": "Software Engineer"
                }
                """.formatted(futureDate);

            given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(invalidJson)
            .when()
                .post(BASE_PATH)
            .then()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("error", equalTo("VALIDATION_ERROR"))
                .body("validationErrors.birthDate", not(empty()));
        }

        @Test
        @DisplayName("Should return 400 Bad Request for invalid calendar date (31-04-2020 - April has 30 days)")
        void createEmployee_invalidCalendarDate() {
            String invalidJson = """
                {
                    "firstName": "John",
                    "middleName": "Michael",
                    "paternalLastName": "Doe",
                    "maternalLastName": "Smith",
                    "age": 30,
                    "gender": "Male",
                    "birthDate": "31-04-2020",
                    "position": "Software Engineer"
                }
                """;

            given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(invalidJson)
            .when()
                .post(BASE_PATH)
            .then()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("error", equalTo("VALIDATION_ERROR"))
                .body("validationErrors.birthDate", not(empty()));
        }

        @Test
        @DisplayName("Should return 400 Bad Request for null age")
        void createEmployee_nullAge() {
            String invalidJson = """
                {
                    "firstName": "John",
                    "middleName": "Michael",
                    "paternalLastName": "Doe",
                    "maternalLastName": "Smith",
                    "age": null,
                    "gender": "Male",
                    "birthDate": "15-05-1994",
                    "position": "Software Engineer"
                }
                """;

            given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(invalidJson)
            .when()
                .post(BASE_PATH)
            .then()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("error", equalTo("VALIDATION_ERROR"))
                .body("validationErrors.age", not(empty()));
        }

        @Test
        @DisplayName("Should return 400 Bad Request for blank gender")
        void createEmployee_blankGender() {
            String invalidJson = """
                {
                    "firstName": "John",
                    "middleName": "Michael",
                    "paternalLastName": "Doe",
                    "maternalLastName": "Smith",
                    "age": 30,
                    "gender": "",
                    "birthDate": "15-05-1994",
                    "position": "Software Engineer"
                }
                """;

            given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(invalidJson)
            .when()
                .post(BASE_PATH)
            .then()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("error", equalTo("VALIDATION_ERROR"))
                .body("validationErrors.gender", not(empty()));
        }
    }

    @Nested
    @DisplayName("GET /employees/{id} Tests (authenticated)")
    @TestSecurity(user = "admin", roles = {"admin"}, authorizationEnabled = false)
    class GetEmployeeByIdTests {

        @Test
        @DisplayName("Should return 200 OK when employee exists")
        void getEmployeeById_found() {
            // First create an employee
            String employeeJson = """
                {
                    "firstName": "John",
                    "middleName": "Michael",
                    "paternalLastName": "Doe",
                    "maternalLastName": "Smith",
                    "age": 30,
                    "gender": "Male",
                    "birthDate": "15-05-1994",
                    "position": "Software Engineer"
                }
                """;

            Long id = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(employeeJson)
            .when()
                .post(BASE_PATH)
            .then()
                .statusCode(201)
                .extract()
                .jsonPath()
                .getLong("id");

            // Now get the employee by ID
            given()
                .accept(ContentType.JSON)
            .when()
                .get(BASE_PATH + "/" + id)
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(id.intValue()))
                .body("firstName", equalTo("John"))
                .body("fullName", equalTo("John Michael Doe Smith"));
        }

        @Test
        @DisplayName("Should return 404 Not Found when employee does not exist")
        void getEmployeeById_notFound() {
            given()
                .accept(ContentType.JSON)
            .when()
                .get(BASE_PATH + "/999999")
            .then()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body("error", equalTo("EMPLOYEE_NOT_FOUND"));
        }
    }

    @Nested
    @DisplayName("PUT /employees/{id} Tests (authenticated)")
    @TestSecurity(user = "admin", roles = {"admin"}, authorizationEnabled = false)
    class UpdateEmployeeTests {

        @Test
        @DisplayName("Should perform partial update and preserve non-updated fields")
        void updateEmployee_partialUpdate() {
            // Create employee first
            String createJson = """
                {
                    "firstName": "John",
                    "middleName": "Michael",
                    "paternalLastName": "Doe",
                    "maternalLastName": "Smith",
                    "age": 30,
                    "gender": "Male",
                    "birthDate": "15-05-1994",
                    "position": "Software Engineer"
                }
                """;

            Long id = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(createJson)
            .when()
                .post(BASE_PATH)
            .then()
                .statusCode(201)
                .extract()
                .jsonPath()
                .getLong("id");

            // Partial update - only change firstName and position
            String updateJson = """
                {
                    "firstName": "Jonathan",
                    "position": "Senior Software Engineer"
                }
                """;

            given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(updateJson)
            .when()
                .put(BASE_PATH + "/" + id)
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("firstName", equalTo("Jonathan"))
                .body("position", equalTo("Senior Software Engineer"))
                // Verify unchanged fields are preserved
                .body("middleName", equalTo("Michael"))
                .body("paternalLastName", equalTo("Doe"))
                .body("maternalLastName", equalTo("Smith"))
                .body("age", equalTo(30))
                .body("gender", equalTo("Male"))
                .body("birthDate", equalTo("15-05-1994"))
                .body("active", equalTo(true));
        }

        @Test
        @DisplayName("Should return 404 Not Found when updating non-existent employee")
        void updateEmployee_notFound() {
            String updateJson = """
                {
                    "firstName": "NewName"
                }
                """;

            given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(updateJson)
            .when()
                .put(BASE_PATH + "/999999")
            .then()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body("error", equalTo("EMPLOYEE_NOT_FOUND"));
        }

        @Test
        @DisplayName("Should validate birthDate format on update")
        void updateEmployee_invalidBirthDateFormat() {
            // Create employee first
            String createJson = """
                {
                    "firstName": "John",
                    "middleName": "Michael",
                    "paternalLastName": "Doe",
                    "maternalLastName": "Smith",
                    "age": 30,
                    "gender": "Male",
                    "birthDate": "15-05-1994",
                    "position": "Software Engineer"
                }
                """;

            Long id = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(createJson)
            .when()
                .post(BASE_PATH)
            .then()
                .statusCode(201)
                .extract()
                .jsonPath()
                .getLong("id");

            // Try to update with invalid birthDate format
            String updateJson = """
                {
                    "birthDate": "1994-05-15"
                }
                """;

            given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(updateJson)
            .when()
                .put(BASE_PATH + "/" + id)
            .then()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("title", equalTo("Constraint Violation"))
                .body("violations", hasSize(2))
                .body("violations[0].field", equalTo("updateEmployee.request.birthDate"));
        }
    }

    @Nested
    @DisplayName("DELETE /employees/{id} Tests (authenticated)")
    @TestSecurity(user = "admin", roles = {"admin"}, authorizationEnabled = false)
    class DeleteEmployeeTests {

        @Test
        @DisplayName("Should delete employee and return 204 No Content")
        void deleteEmployee_success() {
            // Create employee first
            String createJson = """
                {
                    "firstName": "John",
                    "middleName": "Michael",
                    "paternalLastName": "Doe",
                    "maternalLastName": "Smith",
                    "age": 30,
                    "gender": "Male",
                    "birthDate": "15-05-1994",
                    "position": "Software Engineer"
                }
                """;

            Long id = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(createJson)
            .when()
                .post(BASE_PATH)
            .then()
                .statusCode(201)
                .extract()
                .jsonPath()
                .getLong("id");

            // Delete the employee
            given()
            .when()
                .delete(BASE_PATH + "/" + id)
            .then()
                .statusCode(204);

            // Verify it's deleted
            given()
                .accept(ContentType.JSON)
            .when()
                .get(BASE_PATH + "/" + id)
            .then()
                .statusCode(404);
        }

        @Test
        @DisplayName("Should return 404 Not Found when deleting non-existent employee")
        void deleteEmployee_notFound() {
            given()
            .when()
                .delete(BASE_PATH + "/999999")
            .then()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body("error", equalTo("EMPLOYEE_NOT_FOUND"));
        }
    }

    @Nested
    @DisplayName("GET /employees/search Tests (authenticated)")
    @TestSecurity(user = "admin", roles = {"admin"}, authorizationEnabled = false)
    class SearchEmployeeTests {

        @Test
        @DisplayName("Should search employees by firstName case-insensitive partial match")
        void searchByName_firstNameMatch() {
            // Create test employees
            String john = """
                {
                    "firstName": "John",
                    "middleName": "Michael",
                    "paternalLastName": "Doe",
                    "maternalLastName": "Smith",
                    "age": 30,
                    "gender": "Male",
                    "birthDate": "15-05-1994",
                    "position": "Software Engineer"
                }
                """;
            String johnny = """
                {
                    "firstName": "Johnny",
                    "middleName": "Walker",
                    "paternalLastName": "Black",
                    "maternalLastName": "Label",
                    "age": 25,
                    "gender": "Male",
                    "birthDate": "10-03-1999",
                    "position": "Junior Developer"
                }
                """;
            String jane = """
                {
                    "firstName": "Jane",
                    "middleName": "Ann",
                    "paternalLastName": "Smith",
                    "maternalLastName": "Johnson",
                    "age": 28,
                    "gender": "Female",
                    "birthDate": "20-08-1996",
                    "position": "Project Manager"
                }
                """;

            given()
                .contentType(ContentType.JSON)
                .body(john)
            .when()
                .post(BASE_PATH);
            given()
                .contentType(ContentType.JSON)
                .body(johnny)
            .when()
                .post(BASE_PATH);
            given()
                .contentType(ContentType.JSON)
                .body(jane)
            .when()
                .post(BASE_PATH);

            // Search for "john" (case-insensitive)
            given()
                .accept(ContentType.JSON)
            .when()
                .get(BASE_PATH + "/search?name=john&page=0&size=20")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("", hasSize(2))
                .body("firstName", hasItems("John", "Johnny"))
                .header("X-Total-Count", "2");
        }

        @Test
        @DisplayName("Should search employees by middleName partial match")
        void searchByName_middleNameMatch() {
            // Create employee with middle name "Marie"
            String marie = """
                {
                    "firstName": "Alice",
                    "middleName": "Marie",
                    "paternalLastName": "Curie",
                    "maternalLastName": "Skłodowska",
                    "age": 35,
                    "gender": "Female",
                    "birthDate": "07-11-1867",
                    "position": "Scientist"
                }
                """;

            given()
                .contentType(ContentType.JSON)
                .body(marie)
            .when()
                .post(BASE_PATH);

            // Search for "marie"
            given()
                .accept(ContentType.JSON)
            .when()
                .get(BASE_PATH + "/search?name=marie&page=0&size=20")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("", hasSize(1))
                .body("[0].middleName", equalTo("Marie"))
                .header("X-Total-Count", "1");
        }

        @Test
        @DisplayName("Should return empty list when no matches")
        void searchByName_noMatches() {
            given()
                .accept(ContentType.JSON)
            .when()
                .get(BASE_PATH + "/search?name=nonexistent&page=0&size=20")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("", hasSize(0))
                .header("X-Total-Count", "0");
        }

        @Test
        @DisplayName("Should respect pagination in search")
        void searchByName_pagination() {
            // Create 3 employees matching "john"
            for (int i = 1; i <= 3; i++) {
                String emp = """
                    {
                        "firstName": "John%s",
                        "middleName": "Test",
                        "paternalLastName": "Doe",
                        "maternalLastName": "Smith",
                        "age": 30,
                        "gender": "Male",
                        "birthDate": "15-05-1994",
                        "position": "Engineer"
                    }
                    """.formatted(i);
                given()
                    .contentType(ContentType.JSON)
                    .body(emp)
                .when()
                    .post(BASE_PATH);
            }

            // Page 1: size 2
            given()
                .accept(ContentType.JSON)
            .when()
                .get(BASE_PATH + "/search?name=john&page=0&size=2")
            .then()
                .statusCode(200)
                .body("", hasSize(2))
                .header("X-Total-Count", "3");

            // Page 2: size 2 (should have 1 remaining)
            given()
                .accept(ContentType.JSON)
            .when()
                .get(BASE_PATH + "/search?name=john&page=1&size=2")
            .then()
                .statusCode(200)
                .body("", hasSize(1))
                .header("X-Total-Count", "3");
        }

        @Test
        @DisplayName("Should return 400 Bad Request when name parameter is missing")
        void searchByName_missingNameParam() {
            given()
                .accept(ContentType.JSON)
            .when()
                .get(BASE_PATH + "/search?page=0&size=20")
            .then()
                .statusCode(400)
                .contentType(ContentType.JSON)
                .body("error", equalTo("BAD_REQUEST"));
        }
    }

    @Nested
    @DisplayName("Public endpoints (no auth required) Tests")
    class PublicEndpointsTests {

        @Test
        @DisplayName("Should allow access to /q/health without auth")
        void healthEndpoint_public() {
            given()
                .accept(ContentType.JSON)
            .when()
                .get("/q/health")
            .then()
                .statusCode(200);
        }

        @Test
        @DisplayName("Should allow access to /q/openapi without auth")
        void openApiEndpoint_public() {
            given()
                .accept(ContentType.JSON)
            .when()
                .get("/q/openapi")
            .then()
                .statusCode(200);
        }

        @Test
        @DisplayName("Should allow access to /q/swagger-ui without auth")
        void swaggerUiEndpoint_public() {
            given()
            .when()
                .get("/q/swagger-ui/")
            .then()
                .statusCode(anyOf(is(200), is(302))); // May redirect to index.html
        }

        @Test
        @DisplayName("Should allow access to root / without auth (returns 404 if no handler)")
        void rootEndpoint_public() {
            given()
            .when()
                .get("/")
            .then()
                .statusCode(anyOf(is(200), is(404), is(500))); // May not have a root handler
        }
    }
}