package com.movieticket.booking.client;

import com.movieticket.booking.dto.SeatInfo;
import com.movieticket.booking.dto.ShowInfo;
import com.movieticket.common.dto.ApiResponse;
import com.movieticket.common.exception.ExternalServiceException;
import com.movieticket.common.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

/** Synchronous REST client used by Booking Service to read the show/seat catalog owned by Movie Service. */
@Component
public class MovieServiceClient {

    private static final Logger log = LoggerFactory.getLogger(MovieServiceClient.class);

    private final RestTemplate restTemplate;
    private final String movieServiceBaseUrl;

    public MovieServiceClient(RestTemplate restTemplate,
                               @Value("${services.movie-service.url}") String movieServiceBaseUrl) {
        this.restTemplate = restTemplate;
        this.movieServiceBaseUrl = movieServiceBaseUrl;
    }

    public ShowInfo getShow(Long showId) {
        try {
            var response = restTemplate.exchange(
                    movieServiceBaseUrl + "/api/shows/detail/" + showId,
                    org.springframework.http.HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<ShowInfo>>() {}
            );
            return response.getBody() != null ? response.getBody().getData() : null;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Show not found with id " + showId);
        } catch (RestClientException ex) {
            log.error("Failed to fetch show {} from movie-service", showId, ex);
            throw new ExternalServiceException("Movie service is unavailable", ex);
        }
    }

    public List<SeatInfo> getSeatLayout(Long showId) {
        try {
            var response = restTemplate.exchange(
                    movieServiceBaseUrl + "/api/seats/" + showId,
                    org.springframework.http.HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponse<List<SeatInfo>>>() {}
            );
            return response.getBody() != null ? response.getBody().getData() : List.of();
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Show not found with id " + showId);
        } catch (RestClientException ex) {
            log.error("Failed to fetch seat layout for show {} from movie-service", showId, ex);
            throw new ExternalServiceException("Movie service is unavailable", ex);
        }
    }
}
