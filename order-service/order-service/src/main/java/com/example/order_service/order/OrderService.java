package com.example.order_service.order;


import com.example.order_service.productclient.ProductClient;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class OrderService {
  private final OrderRepository repo;
  private final ProductClient productClient;

  public OrderService(OrderRepository repo, ProductClient productClient) {
    this.repo = repo;
    this.productClient = productClient;
  }

  public OrderEntity create(Long productId, int quantity) {
    var product = productClient.getProductById(productId);
    if (product == null || product.id == null) {
      throw new IllegalArgumentException("Product not found: " + productId);
    }

    if (product.stock < quantity) {
      throw new IllegalArgumentException("Not enough stock");
    }

    boolean reserved = productClient.reserveStock(productId, quantity);
    if (!reserved) {
      throw new IllegalStateException("Failed to reserve stock");
    }

    BigDecimal total = product.price.multiply(BigDecimal.valueOf(quantity));
    OrderEntity e = new OrderEntity();
    e.setProductId(productId);
    e.setQuantity(quantity);
    e.setTotalPrice(total);
    e.setStatus(OrderEntity.OrderStatus.CREATED);
    return repo.save(e);
  }

}
