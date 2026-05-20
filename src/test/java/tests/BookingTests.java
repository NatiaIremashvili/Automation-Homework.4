package tests;

import io.qameta.allure.Description;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import models.Booking;
import models.BookingDates;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import steps.BookingSteps;

public class BookingTests {

    private BookingSteps bookingSteps;
    private String token;
    private int bookingId;

    @BeforeClass(alwaysRun = true)
    public void setup() {
        bookingSteps = new BookingSteps();
        token = bookingSteps.createToken("admin", "password123");
    }

    @Test(priority = 1, groups = {"smoke", "regression"})
    @Story("ჯავშნის შექმნა და განახლება")
    @Description("ტესტი 1: ქმნის ჯავშანს, ამოწმებს 200 კოდს, ინახავს ID-ს და ანახლებს მონაცემებს")
    public void testCreateAndModifyBooking() {
        BookingDates dates = new BookingDates("2024-01-01", "2024-01-05");
        Booking newBooking = new Booking("Skillwill", "Academy", 1000, true, dates, "Breakfast");

        Response createResponse = bookingSteps.createBooking(newBooking);
        Assert.assertEquals(createResponse.getStatusCode(), 200);

        bookingId = createResponse.path("bookingid");

        Response getResponse = bookingSteps.getBooking(bookingId);
        Assert.assertEquals(getResponse.getStatusCode(), 200);
        Assert.assertEquals(getResponse.path("firstname"), "Skillwill");
        Assert.assertEquals(getResponse.path("lastname"), "Academy");
        Assert.assertEquals(getResponse.path("depositpaid"), (Boolean) true);

        String updatedNeeds = "Breakfast, Lunch, Room cleaning service";
        Response updateResponse = bookingSteps.updateBookingAdditionalNeeds(bookingId, token, updatedNeeds);
        Assert.assertEquals(updateResponse.getStatusCode(), 200);

        Response getUpdatedResponse = bookingSteps.getBooking(bookingId);
        Assert.assertEquals(getUpdatedResponse.path("additionalneeds"), updatedNeeds);
    }

    @Test(priority = 2, dependsOnMethods = {"testCreateAndModifyBooking"}, groups = {"regression"})
    @Story("ჯავშნის წაშლა")
    @Description("ტესტი 2: შექმნილი ჯავშნის წაშლა,შემოწმება ")
    public void testDeleteBooking() {
        Response deleteResponse = bookingSteps.deleteBooking(bookingId, token);
        Assert.assertEquals(deleteResponse.getStatusCode(), 201);

        Response getDeletedResponse = bookingSteps.getBooking(bookingId);
        Assert.assertEquals(getDeletedResponse.getStatusCode(), 404);
    }
}