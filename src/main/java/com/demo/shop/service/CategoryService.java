package com.demo.shop.service;

import com.demo.shop.entity.Category;
import com.demo.shop.exception.BusinessException;
import com.demo.shop.exception.ResourceNotFoundException;
import com.demo.shop.repository.CategoryRepository;
import com.demo.shop.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Category findById(Long id) {
        Category category = categoryRepository.findById(id).orElse(null);
        if (category == null) {
            throw new ResourceNotFoundException("Category", id);
        }
        return category;
    }

    public Category create(Category category) {
        if (categoryRepository.existsByNameIgnoreCase(category.getName())) {
            throw new BusinessException("Category already exists: " + category.getName());
        }
        category.setId(null);
        return categoryRepository.save(category);
    }

    public Category update(Long id, Category changes) {
        Category existing = findById(id);
        existing.setName(changes.getName());
        existing.setDescription(changes.getDescription());
        return categoryRepository.save(existing);
    }

    public void delete(Long id) {
        Category existing = findById(id);
        if (!productRepository.findByCategoryId(id).isEmpty()) {
            throw new BusinessException("Cannot delete category with products: " + existing.getName());
        }
        categoryRepository.delete(existing);
    }
}
