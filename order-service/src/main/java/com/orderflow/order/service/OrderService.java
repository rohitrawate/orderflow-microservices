package com.orderflow.order.service;

import com.orderflow.order.client.ProductServiceClient;
import com.orderflow.order.client.UserServiceClient;
import com.orderflow.order.model.Order;
import com.orderflow.order.model.OrderStatus;
import com.orderflow.order.repository.OrderRepository;
import com.orderflow.order.dto.CreateOrderRequest;
import com.orderflow.order.dto.OrderResponse;
import com.orderflow.order.dto.UpdateOrderRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserServiceClient userServiceClient;
    private final ProductServiceClient productServiceClient;

    public OrderService(
            OrderRepository orderRepository,
            UserServiceClient userServiceClient,
            ProductServiceClient productServiceClient
    ) {
        this.orderRepository = orderRepository;
        this.userServiceClient = userServiceClient;
        this.productServiceClient = productServiceClient;
    }

    public OrderResponse createOrder(CreateOrderRequest request) {


        System.out.println("=== OrderService createOrder ===");
        // Step 1: Validate request data
        if (request.userId() == null || request.userId() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid user ID"
            );
        }

        if (request.productId() == null || request.productId() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid product ID"
            );
        }

        if (request.quantity() == null || request.quantity() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero"
            );
        }

        System.out.println("=== Verify user exists ===");

        // Step 2: Verify user exists
        userServiceClient.getUserById(request.userId());

        System.out.println("=== Verify product exists ===");
        // Step 3: Verify product exists
        productServiceClient.getProductById(request.productId());

        // Step 4: Atomically check and reserve requested stock
        productServiceClient.reserveStock(
                request.productId(),
                request.quantity()
        );

        // Step 5: Create order after successful stock reservation
        Order order = new Order(
                null,
                request.userId(),
                request.productId(),
                request.quantity(),
                OrderStatus.CREATED
        );

        System.out.println("Before saving order");

        Order savedOrder = orderRepository.save(order);

        System.out.println("After saving order: " + savedOrder.getId());

        return mapToResponse(savedOrder);
    }

    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public OrderResponse getOrderById(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found with id: " + id
                ));

        return mapToResponse(order);
    }

    public OrderResponse updateOrder( Long id, UpdateOrderRequest request)
    {
        Order existingOrder = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found with id: " + id
                ));

        existingOrder.setQuantity(request.quantity());
        existingOrder.setStatus(request.status());

        Order savedOrder = orderRepository.save(existingOrder);

        return mapToResponse(savedOrder);
    }

    public void deleteOrder(Long id) {

        if (!orderRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found with id: " + id
            );
        }
        orderRepository.deleteById(id);
    }

    private OrderResponse mapToResponse(Order order) {

        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                order.getProductId(),
                order.getQuantity(),
                order.getStatus()
        );
    }
}