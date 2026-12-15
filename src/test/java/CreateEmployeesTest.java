import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Optional;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static rest_spec.RestSpec.getInfoByAdminTokenSpec;

@Owner("Алина Суликова")
@Feature("Создание сотрудника")
@Epic("Сотрудники и РОП")
public class CreateEmployeesTest {

    @ParameterizedTest
    @Tag("Сотрудники")
    @Tag("smoke")
    @DisplayName("Сохранение данных по сотрудникам и РОП")
    @Description("""
            Сохранение роли сотрудника в департаменте
            Шаги:
            1. Выполнить POST- запрос с данными о роли, кафедре и SIDом сотрудника
            Ожидаемый результат:
            1. Статус код 200
            2. Success = true
            """)
    @CsvSource({"true, CATHEDRA_HEAD, 162bc096-bb67-11ee-8173-005056bb5e35",
            "false, CATHEDRA_HEAD, 162bc096-bb67-11ee-8173-005056bb5e35"})

    public void createEmployee(String acting, String type, String departmentGuid) {
        Optional<Body> employee = getEmployeeByGuidWithParams(departmentGuid, "Каминер Дмитрий Дмитриевич");

        if (employee.isPresent()) {
            deleteEmployeeByGuid(employee.get().id);
        }

        given()
                .spec(getInfoByAdminTokenSpec())
                .contentType("application/json")
                .body(String.format("{\n" +
                        "  \"acting\": \"%s\",\n" +
                        "  \"type\":\"%s\",\n" +
                        "  \"department_guid\": \"%s\",\n" +
                        "  \"ldap_sid\": \"S-1-5-21-808102982-1354657675-4096807119-46310\"\n" +
                        "}", acting, type, departmentGuid))
                .when()
                .log().all()
                .post("wpd/employees")
                .then()
                .log().all()
                .statusCode(200)
                .body("success", is(true));
        employee = getEmployeeByGuidWithParams(departmentGuid, "Каминер Дмитрий Дмитриевич");

        assertTrue(employee.isPresent(), "Пользователя не существует");
        assertEquals(
                employee.get().acting(), acting , "Acting не соответствует переданному"
        );
    }

    private Optional<Body> getEmployeeByGuidWithParams(String departmentGuid, String name) {
        List<Body> body = given()
                .spec(getInfoByAdminTokenSpec())
                .when()
               // .log().all()
                .get("wpd/employees?page={page}&rows={rows}", 0, 10000)
                .then()
//               .log().all()
                .statusCode(200)
                .extract()
                .jsonPath().getList("data", Body.class);

        return body.stream()
                .peek(System.out::println)
                .filter(element -> element.department_guid.equals(departmentGuid))
                .filter(element -> element.name.equals(name))
                .findFirst();
    }

    private void deleteEmployeeByGuid(String employee_id) {
        given()
                .spec(getInfoByAdminTokenSpec())
                .queryParam("employee_id", employee_id )
                .when()
              //  .log().all()
                .delete("/wpd/employees")
                .then()
              //  .log().all()
                .statusCode(200);
    }

    record Body(String id, String type, String name, String acting, String department_guid, String department_title,
                String person_guid) {
    }
}