import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import requests.body.*;
import response.body.CourierLoginResponse;

import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class CourierCreateTest extends BaseTest {
    @ParameterizedTest
    @MethodSource("dataProvider")
    @DisplayName("Check status code of /courier")
    @Description("Basic test for /courier endpoint")
    public void postCourierStatusCode(String login,String password, String firstName) {
       postCourierCreation(login,password,firstName).then().assertThat().statusCode(201);
       deleteCreatedCourier(login,password);
    }
    @ParameterizedTest
    @MethodSource("dataProvider")
    @DisplayName("Check response body of /courier")
    @Description("Check response body parameters")
    public void postCourierResponseBodyCheck (String login,String password, String firstName){
        postCourierCreation(login,password,firstName).then()
                .assertThat().
                body("ok", equalTo(true));
        deleteCreatedCourier(login,password);
    }
    @ParameterizedTest
    @MethodSource("dataProvider")
    @DisplayName("Duplication check")
    @Description("Check disability of creation same couriers")
    public void postCourierDuplicationCheck (String login,String password, String firstName){
        postCourierCreation(login,password,firstName);
        postCourierCreation(login,password,firstName).then().assertThat().statusCode(409)
                .and().assertThat().body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
        deleteCreatedCourier(login,password);
    }
    @ParameterizedTest
    @MethodSource("missingFieldDataProvider")
    @DisplayName("Check empty required parameters of /courier")
    @Description("Check response with empty required parameters")
    public void postCourierRequiredParametersEmptyCheck (String login,String password, String firstName){
        postCourierCreation(login,password,firstName).then().assertThat().statusCode(400)
                .and()
                .assertThat().
                body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @ParameterizedTest
    @CsvSource({
            "valid_password, valid_name"
    })
    @DisplayName("Check login requirement of /courier")
    @Description("Check response without required parameters")
    public void postCourierWithoutLoginCheck (String password,String firstName){
        CourierCreateWithoutLogin courierCreateWithoutLogin = new CourierCreateWithoutLogin(password,firstName);
        Response response = given()
                .header("Content-Type", "application/json")
                .and()
                .body(courierCreateWithoutLogin)
                .log().all()
                .post("/api/v1/courier");
        response.then().assertThat().statusCode(400)
                .and()
                .assertThat()
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));

    }
    @ParameterizedTest
    @CsvSource({
            "valid_login, valid_name"
    })
    @DisplayName("Check password requirement of /courier")
    @Description("Check response without required parameters")
    public void postCourierWithoutPasswordCheck (String login,String firstName){
        CourierCreateWithoutPassword courierCreateWithoutPassword = new CourierCreateWithoutPassword(login,firstName);
        Response response = given()
                .header("Content-Type", "application/json")
                .and()
                .body(courierCreateWithoutPassword)
                .log().all()
                .post("/api/v1/courier");
        response.then().assertThat().statusCode(400)
                .and()
                .assertThat()
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));

    }

    //шаги
    @Step("Send POST request to /courier")
    public Response postCourierCreation(String login,String password, String firstName) {
        CourierCreate courier = new CourierCreate(login,password,firstName);
        Response response = given()
                .header("Content-Type", "application/json")
                .and()
                .body(courier)
                .log().all()
                .post("/api/v1/courier");
        return response;
    }
    @Step("Get id from /courier/login")
    public int loginCreatedCourier(String login,String password){
        CourierLogin courierLogin = new CourierLogin(login,password);
        CourierLoginResponse response = given()
                .header("Content-Type", "application/json")
                .and()
                .body(courierLogin)
                .post("/api/v1/courier/login")
                .body()
                .as(CourierLoginResponse.class);
return response.getId();
    }
    @Step("Send DELETE request to /courier/id")
    public void deleteCreatedCourier(String login,String password){
        CourierDelete courierDelete = new CourierDelete();
        given()
                .header("Content-Type", "application/json")
                .and()
                .body(courierDelete)
                .when()
                .delete("/api/v1/courier/"+loginCreatedCourier(login,password))
                .then().statusCode(200);
    }

    //тестовые данные
    private static Stream<Arguments> dataProvider() {
        return Stream.of(
                Arguments.of("test_courier","qwerty","TestCourier")
        );
    }
    private static Stream<Arguments> missingFieldDataProvider() {
        return Stream.of(
                Arguments.of("","qwerty","TestCourier"),
                Arguments.of("test_courier","","TestCourier")
        );
    }
}

