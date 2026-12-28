package com.orderflow.product.service;

import com.orderflow.product.dto.CreateProductRequest;
import com.orderflow.product.dto.ProductResponse;
import com.orderflow.product.dto.UpdateProductRequest;
import com.orderflow.product.model.Product;
import com.orderflow.product.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResponse createProduct( CreateProductRequest request)
    {
        if (request.price() == null
                || request.price().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Price must be greater than zero"
            );
        }

        if (request.availableQuantity() == null
                || request.availableQuantity() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Available quantity cannot be negative"
            );
        }
        Product product = new Product(
                null,
                request.name(),
                request.description(),
                request.price(),
                request.availableQuantity()
        );

        return mapToResponse( productRepository.save(product) );
    }

    public List<ProductResponse> getAllProducts() {

        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ProductResponse getProductById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found with ID: " + id
                        )
                );

        return mapToResponse(product);
    }

    public ProductResponse updateProduct( Long id, UpdateProductRequest request)
    {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"
                ));

        existingProduct.setName(request.name());
        existingProduct.setDescription(request.description());
        existingProduct.setPrice(request.price());
        existingProduct.setAvailableQuantity(request.availableQuantity());

        Product savedProduct = productRepository.save(existingProduct);


        return mapToResponse(savedProduct);
    }

    @Transactional
    public void reserveStock(Long productId, Integer requestedQuantity) {

        System.out.println("\t=-=-= ReserveStock -=-=-=\t");
        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                        new RuntimeException("Product not found: " + productId));

        if (requestedQuantity == null || requestedQuantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Requested quantity must be greater than zero"
            );
        }

        int updated = productRepository.reserveStock(
                productId, requestedQuantity
        );

        if (updated == 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Insufficient stock for product ID: " + productId
            );

        }
    }

    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found with id: " + id
                ));

        productRepository.delete(product);
    }

    private void validateProduct(
            java.math.BigDecimal price,
            Integer quantity
    ) {

        if (price == null || price.signum() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Product price must be greater than zero"
            );
        }

        if (quantity == null || quantity < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Available quantity cannot be negative"
            );
        }
    }

    private ProductResponse mapToResponse(Product product) {

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getAvailableQuantity()
        );
    }
}
