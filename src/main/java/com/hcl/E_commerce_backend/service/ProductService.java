
package com.hcl.E_commerce_backend.service;

import com.hcl.E_commerce_backend.model.Product;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.MediaType;

import java.util.Arrays;
import java.util.List;

@Service
public class ProductService {

    private final RestClient restClient;

    public ProductService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://fakestoreapi.com")
                .build();
    }

    public List<Product> getAllProducts() {
        Product[] products = restClient.get()
                .uri("/products")
                .retrieve()
                .body(Product[].class);

        return Arrays.asList(products);
    }

    public Product getProductById(Integer id) {
        return restClient.get()
                .uri("/products/{id}", id)
                .retrieve()
                .body(Product.class);
    }

    public Product addProduct(Product product) {
        return restClient.post()
                .uri("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .body(product)
                .retrieve()
                .body(Product.class);
    }

    public Product updateProduct(Integer id, Product product) {
        return restClient.put()
                .uri("/products/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .body(product)
                .retrieve()
                .body(Product.class);
    }

    public void deleteProduct(Integer id) {
        restClient.delete()
                .uri("/products/{id}", id)
                .retrieve()
                .toBodilessEntity();
    }
}
