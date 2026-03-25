package com.pme.ms_product.services;


import com.pme.ms_product.entities.Category;
import com.pme.ms_product.repositories.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public Category createCategorie(Category cat) {
        cat.setId(null); // force INSERT, ignore any id sent in the request body
        return categoryRepository.save(cat);
    }

    public List<Category> getallCategories(){
        return categoryRepository.findAll();
    }
    
    public Optional<Category> getCategoriesbyId(Long id){
        return categoryRepository.findById(id);
    }

    public Category deleteCategory(Category cat) {
        categoryRepository.delete(cat);
        return cat;
    }

    public Category updateCategory(Category cat) {
        return categoryRepository.save(cat);
    }
    
}
