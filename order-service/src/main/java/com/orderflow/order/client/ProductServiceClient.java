package com.orderflow.order.client;

import com.orderflow.order.client.dto.ProductServiceResponse;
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
public class ProductServiceClient {

    private final RestClient restClient;
//    private final String productServiceBaseUrl;
    private final Retry productServiceRetry;
    private final CircuitBreaker productServiceCircuitBreaker;

    public ProductServiceClient(
            RestClient restClient,
//            @Value("${product.service.base-url}") String productServiceBaseUrl,
            @Qualifier("productServiceRetry")
            Retry productServiceRetry,
            @Qualifier("productServiceCircuitBreaker")
            CircuitBreaker productServiceCircuitBreaker
    ) {
        this.restClient = restClient;
//        this.productServiceBaseUrl = productServiceBaseUrl;
        this.productServiceRetry = productServiceRetry;
        this.productServiceCircuitBreaker = productServiceCircuitBreaker;
    }

    public ProductServiceResponse getProductById(Long productId) {

        System.out.println("=== getProductById ===");
        Supplier<ProductServiceResponse> remoteCall = () ->
                restClient.get()
//                        .uri(productServiceBaseUrl + "/api/products/{id}", productId)
                        .uri("http://product-service/api/products/{id}", productId)
                        .retrieve()
                        .body(ProductServiceResponse.class);

        Supplier<ProductServiceResponse> retryingCall =
                Retry.decorateSupplier(productServiceRetry, remoteCall);

        Supplier<ProductServiceResponse> protectedCall =
                CircuitBreaker.decorateSupplier(
                        productServiceCircuitBreaker,
                        retryingCall
                );

        try {
            ProductServiceResponse response = protectedCall.get();

            if (response == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Empty response received from Product Service"
                );
            }

            return response;

        } catch (HttpClientErrorException.NotFound ex) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product not found with id: " + productId
            );

        } catch (CallNotPermittedException ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Product Service circuit is OPEN. Try again later."
            );

        } catch (HttpServerErrorException | ResourceAccessException ex) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Product Service is unavailable after retry attempts"
            );

        } catch (HttpClientErrorException ex) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unexpected client error from Product Service"
            );

        } catch (RestClientException ex) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Communication error with Product Service"
            );
        }
    }
///*   Plain ==========
    public void reserveStock(Long productId, Integer quantity) {
        try {
            restClient.post()
                    .uri("http://product-service/api/products/{id}/reserve?quantity={quantity}",
                            productId, quantity)
                    .retrieve()
                    .toBodilessEntity();

        } catch (HttpClientErrorException.Conflict ex) {

            System.out.println("Error Status: " + ex.getStatusCode());

            System.out.println("Error Message: " + ex.getResponseBodyAsString());

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unable to place order: " + ex.getResponseBodyAsString()
            );
        }
    }
}
