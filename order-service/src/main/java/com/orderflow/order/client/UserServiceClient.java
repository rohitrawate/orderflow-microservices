package com.orderflow.order.client;

import com.orderflow.order.client.dto.UserServiceResponse;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.function.Supplier;

@Component
public class UserServiceClient {

    private final RestClient restClient;
    private final String userServiceBaseUrl;
    private final Retry userServiceRetry;
    private final CircuitBreaker userServiceCircuitBreaker;

    public UserServiceClient(
            RestClient restClient,
            @Value("${user.service.base-url}") String userServiceBaseUrl,
            @Qualifier("userServiceRetry") Retry userServiceRetry,
            @Qualifier("userServiceCircuitBreaker")
            CircuitBreaker userServiceCircuitBreaker
    ) {
        this.restClient = restClient;
        this.userServiceBaseUrl = userServiceBaseUrl;
        this.userServiceRetry = userServiceRetry;
        this.userServiceCircuitBreaker = userServiceCircuitBreaker;
    }

    public UserServiceResponse getUserById(Long userId) {

        System.out.println("--- User Client getbyId ---");
        Supplier<UserServiceResponse> remoteCall = () ->
                restClient.get()
//                        .uri(userServiceBaseUrl + "/api/users/{id}", userId)
                        .uri("http://user-service/api/users/{id}", userId)
                        .retrieve()
                        .body(UserServiceResponse.class);

        System.out.println("--- User Client retryingCall ---");
        // Retry temporary failures
        Supplier<UserServiceResponse> retryingCall =
                Retry.decorateSupplier(userServiceRetry, remoteCall);

        System.out.println("--- User Client protectedCall (Circuit breaker) ---");
        // Circuit breaker protects the complete retry operation
        Supplier<UserServiceResponse> protectedCall =
                CircuitBreaker.decorateSupplier(
                        userServiceCircuitBreaker,
                        retryingCall
                );

        try {

            UserServiceResponse response = protectedCall.get();

            if (response == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Empty response received from User Service"
                );
            }
            return response;

        } catch (HttpClientErrorException.NotFound ex) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found with id: " + userId
            );

        } catch (CallNotPermittedException ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "User Service circuit is OPEN. Try again later."
            );

        } catch (HttpServerErrorException | ResourceAccessException ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "User Service is unavailable after retry attempts"
            );

        } catch (HttpClientErrorException ex) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unexpected client error from User Service"
            );

        } catch (RestClientException ex) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Communication error with User Service"
            );
        }
    }
}