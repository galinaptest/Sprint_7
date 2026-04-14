import io.qameta.allure.Description;
import io.qameta.allure.Step;
import org.hamcrest.MatcherAssert;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import response.body.OrderListResponse;


import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

public class OrderListTest extends BaseTest{
    @Test
    @DisplayName("Check response of /orders")
    @Description("Check response of /orders endpoint")
    public void getOrderListResponseCheck() {
        MatcherAssert.assertThat(getOrderList().getOrders(), notNullValue());

    }
    @Step("Send GET request to /orders")
    public OrderListResponse getOrderList(){
       return given()
                .header("Content-Type", "application/json")
                .get("/api/v1/orders")
                .body().as(OrderListResponse.class);
    }
}
