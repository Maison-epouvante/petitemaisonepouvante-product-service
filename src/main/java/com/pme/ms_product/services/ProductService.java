package com.pme.ms_product.services;


import com.pme.ms_product.entities.Product;
import com.pme.ms_product.entities.Product;
import com.pme.ms_product.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    public Product createProduct(Product product) {
        return productRepository.save(product);

    }

    public List<Product> getallProducts(){
        return productRepository.findAll();
    }



    public Optional<Product> getProductsbyId(Long id){
        return productRepository.findById(id);
    }

    public Product deleteProduct(Product prod) {
        productRepository.delete(prod);
        return prod;
    }

    public Product updateProduct(Product prod) {
        return productRepository.save(prod);
    }
}
