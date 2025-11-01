package com.example.order_service.productclient;


import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ProductClient {
  private final RestClient rc;

  public ProductClient(RestClient productRestClient) {
    this.rc = productRestClient;
  }

  public ProductDTO getProductById(Long id) {
    return rc.get()
        .uri("/products/{id}", id)
        .retrieve()
        .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {}) // 404 -> null döneceğiz
        .body(ProductDTO.class);
  }
  public boolean reserveStock(Long productId, int quantity) {
    try {
      rc.put()
          .uri("/products/{id}/reserve", productId)
          .body(new Quantity(quantity))
          .retrieve()
          .toBodilessEntity();
      return true;
    } catch (Exception ex) {
      return false;
    }
  }

  record Quantity(Integer quantity) {}


  public static class ProductDTO {
    public Long id;
    public String name;
    public java.math.BigDecimal price;
    public Integer stock;
  }
}
