package com.orderflow.order.model;

import jakarta.persistence.*;

@Entity
@Table(name = "orders")
public class Order {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long userId;

  private Long productId;

  private Integer quantity;

  @Enumerated(EnumType.STRING)
  private OrderStatus status;

  protected Order() {
    // Required by JPA
  }

  public Order(
          Long id,
          Long userId,
          Long productId,
          Integer quantity,
          OrderStatus status
  ) {
    this.id = id;
    this.userId = userId;
    this.productId = productId;
    this.quantity = quantity;
    this.status = status;
  }

  public Long getId() {
    return id;
  }

  public Long getUserId() {
    return userId;
  }

  public Long getProductId() {
    return productId;
  }

  public Integer getQuantity() {
    return quantity;
  }

  public OrderStatus getStatus() {
    return status;
  }

  public void setQuantity(Integer quantity) {
    this.quantity = quantity;
  }

  public void setStatus(OrderStatus status) {
    this.status = status;
  }
}