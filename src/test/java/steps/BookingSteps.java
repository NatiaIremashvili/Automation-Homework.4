package steps;

import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.Booking;

import java.util.HashMap;
import java.util.Map;

public class BookingSteps {

    static {
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
    }

    @Step("ავტორიზაციის ტოკენის შექმნა")
    public String createToken(String username, String password) {
        Map<String, String> authBody = new HashMap<>();
        authBody.put("username", username);
        authBody.put("password", password);

        return RestAssured.given()
                .filter(new AllureRestAssured())
                .contentType(ContentType.JSON)
                .body(authBody)
                .when()
                .post("/auth")
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }

    @Step("ახალი ჯავშნის შექმნა")
    public Response createBooking(Booking booking) {
        return RestAssured.given()
                .filter(new AllureRestAssured())
                .contentType(ContentType.JSON)
                .body(booking)
                .when()
                .post("/booking");
    }

    @Step("ჯავშნის წაკითხვა ID-ით: {bookingId}")
    public Response getBooking(int bookingId) {
        return RestAssured.given()
                .filter(new AllureRestAssured())
                .when()
                .get("/booking/" + bookingId);
    }

    @Step("ჯავშნის ნაწილობრივი განახლება (PATCH) ID-ით: {bookingId}")
    public Response updateBookingAdditionalNeeds(int bookingId, String token, String additionalNeeds) {
        Map<String, String> patchBody = new HashMap<>();
        patchBody.put("additionalneeds", additionalNeeds);

        return RestAssured.given()
                .filter(new AllureRestAssured())
                .contentType(ContentType.JSON)
                .header("Cookie", "token=" + token)
                .body(patchBody)
                .when()
                .patch("/booking/" + bookingId);
    }

    @Step("ჯავშნის წაშლა ID-ით: {bookingId}")
    public Response deleteBooking(int bookingId, String token) {
        return RestAssured.given()
                .filter(new AllureRestAssured())
                .header("Cookie", "token=" + token)
                .when()
                .delete("/booking/" + bookingId);
    }
}