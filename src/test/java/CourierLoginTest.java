import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.body.CourierCreate;
import requests.body.CourierDelete;
import requests.body.CourierLogin;
import response.body.CourierLoginResponse;

import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class CourierLoginTest extends BaseTest{
    @ParameterizedTest
    @MethodSource("dataProvider")
    @DisplayName("Check status code of /courier/login")
    @Description("Basic test for /courier/login endpoint")
    public void postCourierLoginStatusCode(String login,String password, String firstName) {
        postCourierCreation(login,password,firstName);
        Response response = loginCreatedCourier(login,password);
        response.then().assertThat().statusCode(200);
        int id = response.body()
                .as(CourierLoginResponse.class).getId();
        deleteCreatedCourier(id);
    }
    @ParameterizedTest
    @MethodSource("missingFieldDataProvider")
    @DisplayName("Check empty required parameters of /courier/login")
    @Description("Check response with empty required parameters")
    public void postCourierLoginRequiredParametersEmptyCheck (String login,String password){
        loginCreatedCourier(login,password).then().assertThat().statusCode(400)
                .and()
                .assertThat().
                body("message", equalTo("Недостаточно данных для входа"));
    }
    @ParameterizedTest
    @MethodSource("dataProvider")
    @DisplayName("Check error for wrong credentials in /courier/login")
    @Description("Check error for wrong login or password in /courier/login endpoint")
    public void postCourierLoginWrongCredentials(String login,String password, String firstName) {
        postCourierCreation(login,password,firstName);
        Response errorLogin = loginCreatedCourier(login+"1",password);
        errorLogin.then().assertThat().statusCode(404)
                .and()
                .assertThat().
                body("message", equalTo("Учетная запись не найдена"));
        Response errorPassword = loginCreatedCourier(login,password+"1");
        errorPassword.then().assertThat().statusCode(404)
                .and()
                .assertThat().
                body("message", equalTo("Учетная запись не найдена"));
        Response response = loginCreatedCourier(login,password);
        int id = response.body()
                .as(CourierLoginResponse.class).getId();
        deleteCreatedCourier(id);
    }
    @ParameterizedTest
    @MethodSource("nonExistentUserDataProvider")
    @DisplayName("Check error non existent user in /courier/login")
    @Description("Check error for login or password of non existent user in /courier/login endpoint")
    public void postCourierLoginNonExistent(String login, String password) {
        Response errorLogin = loginCreatedCourier(login,password);
        errorLogin.then().assertThat().statusCode(404)
                .and()
                .assertThat().
                body("message", equalTo("Учетная запись не найдена"));

    }
    @ParameterizedTest
    @MethodSource("dataProvider")
    @DisplayName("Check success response of /courier/login")
    @Description("Check user id in success response of /courier/login endpoint")
    public void postCourierLoginSuccess(String login, String password, String firstName) {
        postCourierCreation(login,password,firstName);
        Response response = loginCreatedCourier(login,password);
        response.then().assertThat().
                body("id", notNullValue()).and().assertThat().body("id", instanceOf(Integer.class));
        int id = response.body()
                .as(CourierLoginResponse.class).getId();
        deleteCreatedCourier(id);

    }


    @Step("Send POST request to /courier")
    public void postCourierCreation(String login,String password, String firstName) {
        CourierCreate courier = new CourierCreate(login,password,firstName);
       given()
                .header("Content-Type", "application/json")
                .and()
                .body(courier)
                .log().all()
                .post("/api/v1/courier");

    }
    @Step("Send POST request to /courier/login")
    public Response loginCreatedCourier(String login,String password){
        CourierLogin courierLogin = new CourierLogin(login,password);
        Response response = given()
                .header("Content-Type", "application/json")
                .and()
                .body(courierLogin)
                .log().all()
                .post("/api/v1/courier/login");
        return response;
    }
    @Step("Send DELETE request to /courier/id")
    public void deleteCreatedCourier(int id){
        CourierDelete courierDelete = new CourierDelete();
        given()
                .header("Content-Type", "application/json")
                .and()
                .body(courierDelete)
                .when()
                .delete("/api/v1/courier/"+id)
                .then().statusCode(200);
    }

    //тестовые данные
    private static Stream<Arguments> dataProvider() {
        return Stream.of(
                Arguments.of("auth","qwerty","Courier ForLogin")
        );
    }

    private static Stream<Arguments> missingFieldDataProvider() {
        return Stream.of(
                Arguments.of("","qwerty"),
                Arguments.of("test_courier","")
        );
    }
    private static Stream<Arguments> nonExistentUserDataProvider() {
        return Stream.of(
                Arguments.of("nonexistentuser","anypassword")
        );
    }
}
