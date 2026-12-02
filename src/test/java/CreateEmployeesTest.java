import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static rest_spec.RestSpec.getInfoByAdminTokenSpec;

@Owner("Алина Суликова")
@Feature("Создание сотрудника")
@Epic("Сотрудники и РОП")
public class CreateEmployeesTest {
    @Test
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
    public void createEmployee(){
        given()
                .spec(getInfoByAdminTokenSpec())
                .contentType("application/json")
                .body("{\n" +
                        "  \"acting\": true," +
                        "  \"type\": \"CATHEDRA_HEAD\",\n" +
                        "  \"department_guid\": \"3fa85f64-5717-4562-b3fc-2c963f66afa6\",\n" +
                        "  \"ldap_sid\": \"S-1-5-21-808102982-1354657675-4096807119-46310\"\n" +
                        "}")
        .when()
                .post("wpd/employees")
        .then()
                .statusCode(200)
                .body("success", is(true));
    }
    public static void main (String[] args) {
        List<Body> body = given()
                .spec(getInfoByAdminTokenSpec())
        .when()
                .log().all()
                .get("wpd/employees?page={page}&rows={rows}", 0, 10)
        .then()
//                .log().all()
                .statusCode(200)
                .extract()
                .jsonPath().getList("data", Body.class);

        body.forEach(System.out::println);
    }
record Body(String id, String type, String name, String acting, String department_guid, String department_title, String person_guid){}
}
//отсортировать боди ответа по нужному значению (каминер + dig head + action) чтобы получить айди