import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static rest_spec.RestSpec.getInfoByAdminTokenSpec;

@Owner("Алина Суликова")
@Feature("Получение семестров РУП")
@Epic("Конструктор расписания")
public class GetWEPSemestersTest {
    @Test
    @Tag("Конструктор расписания")
    @Tag("smoke")
    @DisplayName("Получение семестров РУП с учетом фильтрации")
    @Description("""
            Проверка получения семестров РУП
            с учетом переданных параметров фильтрации в боди

            Шаги:
            1. Выполнить POST-запрос с параметрами фильтрации в боди
            2. Получить список семестров РУП
            3. Проверить соответствие полученных данных переданным параметрам

            Ожидаемый результат:
            1. Статус код 200
            2. Success = true
            3. Список семестров не пустой
            """)

    public void getWEPSemesters() {
        String body = """
                            {
                  "semester_number": 1,
                  "speciality_title": null,
                  "specialization_title": null,
                  "schedule_type": null,
                  "lesson_projects_exists": true,
                  "year": 2026,
                  "page": 0,
                  "rows": 30,
                  "course": 2,
                  "status": null
                }
                """;
        given()
                .spec(getInfoByAdminTokenSpec())
                .body(body)
        .when()
                .post("working-edu-plan-semesters")
        .then()
                .log().all()
                .statusCode(200)
                .body("success", is(true))
                .body("totalCount", notNullValue());
    }
}
//проверить что в боди.дата приходит totalCount не налл ,+
//Создать что для всех рекордов которые создавались в папке срс мэйн чтобы не прописывать классы внутри теста. Создать папку maim/java в нее все
//написать теги +