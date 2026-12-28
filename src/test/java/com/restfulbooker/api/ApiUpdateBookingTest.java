package com.restfulbooker.api;

import com.restfulbooker.api.api.AuthApi;
import com.restfulbooker.api.api.BookingApi;
import com.restfulbooker.api.config.Config;
import com.restfulbooker.api.payloads.Auth;
import com.restfulbooker.api.payloads.BookingResponse;
import com.restfulbooker.api.payloads.lombok.Booking;
import com.restfulbooker.api.payloads.lombok.BookingDates;
import com.restfulbooker.api.payloads.lombok.UpdateBookingResponse;
import io.restassured.response.Response;
import org.approvaltests.Approvals;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ApiUpdateBookingTest {

    @Test
    public void putUpdateBooking() {
        String username = Config.getProperty("username");
        String password = Config.getProperty("password");

        Auth auth = new Auth.Builder()
                .setUsername(username)
                .setPassword(password)
                .build();
        Response response = AuthApi.postAuth(auth);
        Approvals.verify(response.getStatusCode());
        String actualToken = response.getBody().jsonPath().get("token").toString();

        BookingDates dates = new BookingDates();
        Booking payload = Booking.builder()
                .firstname("Mary")
                .lastname("White")
                .totalprice(200)
                .depositpaid(true)
                .bookingdates(dates)
                .additionalneeds("None")
                .build();

        BookingResponse createdBookingResponse = BookingApi.postBooking(payload).as(BookingResponse.class);
        Approvals.verify(response.getStatusCode());
        System.out.println(createdBookingResponse.getBooking().toString());
        int bookingId = createdBookingResponse.getBookingid();

        Booking updatePayload = Booking.builder()
                .firstname("Mary")
                .lastname("Black")
                .totalprice(200)
                .depositpaid(true)
                .bookingdates(dates)
                .additionalneeds("None")
                .build();

        UpdateBookingResponse createdUpdateBookingResponse = BookingApi.updateBooking(bookingId, actualToken, updatePayload).as(UpdateBookingResponse.class);
        System.out.println(createdUpdateBookingResponse.toString());

        Booking responseGetBookingBuId = BookingApi.getBooking(bookingId, "application/json").as(Booking.class);
        assertEquals(updatePayload, responseGetBookingBuId, "Received booking is not as expected");
    }
}