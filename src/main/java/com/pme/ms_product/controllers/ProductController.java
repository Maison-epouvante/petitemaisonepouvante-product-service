package com.pme.ms_product.controllers;

import com.pme.ms_product.DTO.CategoryResponse;
import com.pme.ms_product.DTO.ProductResponse;
import com.pme.ms_product.entities.Category;
import com.pme.ms_product.entities.Product;
import com.pme.ms_product.request.ProductRequest;
import com.pme.ms_product.services.CategoryService;
import com.pme.ms_product.services.ProductService;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping("/test")
    public ResponseEntity<java.util.Map<String, String>> test() {
        return ResponseEntity.ok(java.util.Map.of("message", "Product Service OK"));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(@RequestBody  ProductRequest request) {
        Category category = categoryService.getCategoriesbyId(request.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, String.format("Category non trouvée avec l'id :"+ request.getCategoryId())));

        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(category);

        Product savedProduct = productService.createProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToProductResponse(savedProduct));
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>>getAllProducts(){
        List<Product> productlist = productService.getallProducts();
        List<ProductResponse> productresponse = productlist.stream().map(this::convertToProductResponse).toList();

        return ResponseEntity.ok(productresponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable Long id) {
        Product product = productService.getProductsbyId(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, String.format("Product non trouvée avec l'id :"+ id)));
        ProductResponse productResponse = convertToProductResponse(product);

        return ResponseEntity.ok(productResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        Product product = productService.getProductsbyId(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, String.format("Product non trouvée avec l'id :"+ id)));
        productService.deleteProduct(product);
        return ResponseEntity.noContent().build();
    }

    @PutMapping
    public ResponseEntity<Product> updateProduct(@RequestBody Product prod) {
        Product product = productService.updateProduct(prod);
        return ResponseEntity.status(HttpStatus.OK).body(product);
    }

    private ProductResponse convertToProductResponse(Product product) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setStock(product.getStock());
        response.setImageUrl(product.getImageUrl());
        response.setExclusive(product.getExclusive());
        response.setCategory(convertToCategoryResponse(product.getCategory()));
        return response;
    }

    private CategoryResponse convertToCategoryResponse(Category category) {
        CategoryResponse response = new CategoryResponse();
        response.setId(category.getId());
        response.setName(category.getName());
        response.setDescription(category.getDescription());
        return response;
    }


}
