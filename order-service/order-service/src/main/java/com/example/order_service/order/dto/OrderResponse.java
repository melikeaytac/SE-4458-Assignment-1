package com.example.order_service.order.dto;


import java.math.BigDecimal;

public class OrderResponse {
  private Long id;
  private Long productId;
  private Integer quantity;
  private BigDecimal totalPrice;
  private String status;

  public OrderResponse(Long id, Long productId, Integer quantity, BigDecimal totalPrice, String status) {
    this.id = id; this.productId = productId; this.quantity = quantity; this.totalPrice = totalPrice; this.status = status;
  }

  public Long getId() { return id; }
  public Long getProductId() { return productId; }
  public Integer getQuantity() { return quantity; }
  public BigDecimal getTotalPrice() { return totalPrice; }
  public String getStatus() { return status; }
}
