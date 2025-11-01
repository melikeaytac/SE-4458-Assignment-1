package com.example.order_service.order;


import com.example.order_service.order.dto.CreateOrderRequest;
import com.example.order_service.order.dto.OrderResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {
  private final OrderRepository repo;
  private final OrderService service;

  public OrderController(OrderRepository repo, OrderService service) {
    this.repo = repo;
    this.service = service;
  }

  @PostMapping
  public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest req) {
    var saved = service.create(req.getProductId(), req.getQuantity());
    return ResponseEntity.created(URI.create("/orders/" + saved.getId()))
        .body(toResp(saved));
  }

  @GetMapping("/{id}")
  public ResponseEntity<OrderResponse> get(@PathVariable Long id) {
    return repo.findById(id)
        .map(this::toResp)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }
  @GetMapping
  public List<OrderResponse> list() {
    return repo.findAll().stream().map(this::toResp).toList();
  }


  private OrderResponse toResp(OrderEntity e) {
    return new OrderResponse(e.getId(), e.getProductId(), e.getQuantity(), e.getTotalPrice(), e.getStatus().name());
  }
}
