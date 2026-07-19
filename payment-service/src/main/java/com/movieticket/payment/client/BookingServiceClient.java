package com.movieticket.payment.client;

import com.movieticket.common.dto.ApiResponse;
import com.movieticket.common.exception.ExternalServiceException;
import com.movieticket.common.exception.ResourceNotFoundException;
import com.movieticket.payment.dto.BookingInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/** Talks to Booking Service's internal endpoints to verify booking details and to confirm/fail bookings after payment. */
@Component
public class BookingServiceClient {

    private static final Logger log = LoggerFactory.getLogger(BookingServiceClient.class);

    private final RestTemplate restTemplate;
    private final String bookingServiceBaseUrl;

    public BookingServiceClient(RestTemplate restTemplate,
                                 @Value("${services.booking-service.url}") String bookingServiceBaseUrl) {
        this.restTemplate = restTemplate;
        this.bookingServiceBaseUrl = bookingServiceBaseUrl;
    }

    public BookingInfo getBooking(Long bookingId) {
        try {
            var response = restTemplate.exchange(
                    bookingServiceBaseUrl + "/internal/bookings/" + bookingId,
                    HttpMethod.GET, null,
                    new ParameterizedTypeReference<ApiResponse<BookingInfo>>() {}
            );
            return response.getBody() != null ? response.getBody().getData() : null;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Booking not found with id " + bookingId);
        } catch (RestClientException ex) {
            log.error("Failed to fetch booking {} from booking-service", bookingId, ex);
            throw new ExternalServiceException("Booking service is unavailable", ex);
        }
    }

    public void confirmBooking(Long bookingId) {
        try {
            restTemplate.put(bookingServiceBaseUrl + "/internal/bookings/" + bookingId + "/confirm", null);
        } catch (RestClientException ex) {
            log.error("Failed to confirm booking {} on booking-service", bookingId, ex);
            throw new ExternalServiceException("Booking service is unavailable", ex);
        }
    }

    public void failBooking(Long bookingId) {
        try {
            restTemplate.put(bookingServiceBaseUrl + "/internal/bookings/" + bookingId + "/fail", null);
        } catch (RestClientException ex) {
            log.error("Failed to mark booking {} as failed on booking-service", bookingId, ex);
            throw new ExternalServiceException("Booking service is unavailable", ex);
        }
    }
}
