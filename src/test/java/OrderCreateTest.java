import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.body.OrderCreate;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;


public class OrderCreateTest extends BaseTest{
    @ParameterizedTest
    @MethodSource("dataProvider")
    @DisplayName("Check color parameter of /orders")
    @Description("Check color parameter of /orders endpoint")
    public void postOrderCreateColorCheck(String firstName, String lastName, String address, String metroStation, String phone,
                                     int rentTime, String deliveryDate,
                                     String comment, ArrayList<String> color) {
postOrderCreation(firstName, lastName, address, metroStation, phone, rentTime, deliveryDate,
        comment, color).then().assertThat().statusCode(201);

    }
    @ParameterizedTest
    @MethodSource("dataProvider")
    @DisplayName("Check response parameter of /orders")
    @Description("Check response parameter of /orders endpoint")
    public void postOrderCreateResponseCheck(String firstName, String lastName, String address, String metroStation, String phone,
                                     int rentTime, String deliveryDate,
                                     String comment, ArrayList<String> color) {
        postOrderCreation(firstName, lastName, address, metroStation, phone, rentTime, deliveryDate,
                comment, color).then().assertThat().body("track", notNullValue())
                .and().assertThat().body("track", instanceOf(Integer.class));

    }
    @Step("Send POST request to /orders")
    public Response postOrderCreation(String firstName, String lastName, String address, String metroStation, String phone,
                                  int rentTime, String deliveryDate,
                                  String comment, ArrayList<String> color) {
        OrderCreate order = new OrderCreate(firstName, lastName, address, metroStation, phone, rentTime, deliveryDate,
                 comment, color);
       return given()
                .header("Content-Type", "application/json")
                .and()
                .body(order)
                .log().all()
                .post("/api/v1/orders");

    }
    //тестовые данные
    private static Stream<Arguments> dataProvider() {
        return Stream.of(
                Arguments.of("Имя", "Фамилия", "МОСКВА", "4","+79219219292",
                        4,"2026-07-31","Привезите лучший самокат", new ArrayList<>(Arrays.asList("BLACK", "GREY"))),
                 Arguments.of("ПЕТР", "ПЕТРОВ", "Москва, ул.Строителей, д.25, кв.12", "Комсомольская",
                                "89999219292",100,"2026-06-06","Привезите лучший самокат", new ArrayList<>(Arrays.asList("BLACK"))),
                Arguments.of("ПЕТР", "ПЕТРОВ", "Москва, ул.Строителей, д.25, кв.12", "Комсомольская",
                        "89999219292",100,"2026-06-06","Привезите лучший самокат", new ArrayList<>(Arrays.asList("GREY"))),
                Arguments.of("ПЕТР", "ПЕТРОВ", "Москва, ул.Строителей, д.25, кв.12", "Комсомольская",
                        "89999219292",100,"2026-06-06","Привезите лучший самокат", null)

        );
    }
}
