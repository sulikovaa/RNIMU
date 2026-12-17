package schedule_constructor;


import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static rest_spec.RestSpec.getInfoByAdminTokenSpec;

//тут написать аннотации
public class GetScheduleConstructorTest {
    //тут тоже написать аннотации
    @Test
    public void getScheduleProject() {
        String wepSemester = "02548083-c494-402a-9ba6-96472bf524a9";
        given()
                .spec(getInfoByAdminTokenSpec())
                .queryParam("wep_semester_guid", wepSemester)
        .when()
                .get("schedule/project")
        .then()
                .log().all()
                .statusCode(200)
                .body("success", is(true))
                .body("data", notNullValue());
        changeScheduleStatus(wepSemester, "ON_CORRECTION");
    }
    public void changeScheduleStatus(String wepSemester, String scheduleStatus) {
        String body = String.format(
                """
                        {
                          "wep_semester_id": "%s",
                          "schedule_status": "%s",\s
                          "comment": "автотест изменения статуса проекта занятий"
                        }
                        """, wepSemester, scheduleStatus);
        given()
                .spec(getInfoByAdminTokenSpec())
                .body(body)
        .when()
                .log().all()
                .post("schedule/project/status")
        .then()
                .log().all()
                .statusCode(200)
                .body("success", is(true));
    }
}
//1 получение семестра руп
// 2 изменение статуса - разутверждение,
// 3 надо создать занятие в разутвержденном расписании,
// 4 утвердить его снова и проверить версию
//переименовать первый тест по длинному