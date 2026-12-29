
package com.hcl.E_commerce_backend.service;

import com.hcl.E_commerce_backend.dto.FakeStoreProduct;
import com.hcl.E_commerce_backend.exception.ResourceNotFoundException;
import com.hcl.E_commerce_backend.model.Product;
import com.hcl.E_commerce_backend.repository.ProductRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final RestClient restClient;

    public ProductService(
            ProductRepository productRepository,
            RestClient.Builder restClientBuilder) {

        this.productRepository = productRepository;
        this.restClient = restClientBuilder
                .baseUrl("https://fakestoreapi.com")
                .build();
    }

    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with ID: " + id));
    }

    public Product addProduct(Product product) {
        product.setId(null);
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product updatedProduct) {
        Product existingProduct = getProductById(id);

        existingProduct.setTitle(updatedProduct.getTitle());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setCategory(updatedProduct.getCategory());
        existingProduct.setImage(updatedProduct.getImage());
        existingProduct.setRatingRate(updatedProduct.getRatingRate());
        existingProduct.setRatingCount(updatedProduct.getRatingCount());

        return productRepository.save(existingProduct);
    }

    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productRepository.delete(product);
    }

    public List<Product> importFakeStoreProducts() {

        FakeStoreProduct[] fakeProducts = restClient.get()
                .uri("/products")
                .retrieve()
                .body(FakeStoreProduct[].class);

        List<Product> products = new ArrayList<>();

        if (fakeProducts == null) {
            return products;
        }

        for (FakeStoreProduct fakeProduct : fakeProducts) {

            Product product = new Product();

            product.setTitle(fakeProduct.getTitle());
            product.setPrice(fakeProduct.getPrice());
            product.setDescription(fakeProduct.getDescription());
            product.setCategory(fakeProduct.getCategory());
            product.setImage(fakeProduct.getImage());

            if (fakeProduct.getRating() != null) {
                product.setRatingRate(fakeProduct.getRating().getRate());
                product.setRatingCount(fakeProduct.getRating().getCount());
            }

            products.add(product);
        }

        return productRepository.saveAll(products);
    }
}
