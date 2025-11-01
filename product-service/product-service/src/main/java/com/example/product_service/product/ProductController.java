package com.example.product_service.product;

import com.example.product_service.product.dto.CreateProductRequest;
import com.example.product_service.product.dto.ProductResponse;
import com.example.product_service.product.dto.ReserveStockRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {
  private final ProductRepository repo;

  public ProductController(ProductRepository repo) {
    this.repo = repo;
  }

  @PostMapping
  public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest req) {
    Product p = new Product();
    p.setName(req.getName());
    p.setPrice(req.getPrice());
    p.setStock(req.getStock());
    Product saved = repo.save(p);
    return ResponseEntity.created(URI.create("/products/" + saved.getId()))
        .body(toResp(saved));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ProductResponse> get(@PathVariable Long id) {
    return repo.findById(id)
        .map(p -> ResponseEntity.ok(toResp(p)))
        .orElse(ResponseEntity.notFound().build());
  }
  @PutMapping("/{id}/reserve")
  public ResponseEntity<Void> reserveStock(@PathVariable Long id, @Valid @RequestBody ReserveStockRequest req) {
    var product = repo.findById(id).orElse(null);
    if (product == null) return ResponseEntity.notFound().build();

    if (product.getStock() < req.getQuantity()) {
      return ResponseEntity.badRequest().build();
    }

    product.setStock(product.getStock() - req.getQuantity());
    repo.save(product);
    return ResponseEntity.noContent().build();
  }

  @GetMapping
  public List<ProductResponse> list() {
    return repo.findAll().stream().map(this::toResp).toList();
  }

  private ProductResponse toResp(Product p) {
    return new ProductResponse(p.getId(), p.getName(), p.getPrice(), p.getStock());
  }
}
