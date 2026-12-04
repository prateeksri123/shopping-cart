package com.demo.shop.service;

import com.demo.shop.entity.Product;
import com.demo.shop.exception.BusinessException;
import com.demo.shop.exception.ResourceNotFoundException;
import com.demo.shop.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    public ProductService(ProductRepository productRepository, CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product findById(Long id) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            throw new ResourceNotFoundException("Product", id);
        }
        return product;
    }

    @Transactional(readOnly = true)
    public List<Product> search(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    @Transactional(readOnly = true)
    public List<Product> findByCategory(Long categoryId) {
        categoryService.findById(categoryId);
        return productRepository.findByCategoryId(categoryId);
    }

    @Transactional(readOnly = true)
    public List<Product> findLowStock(int threshold) {
        return productRepository.findByStockQuantityLessThan(threshold);
    }

    public Product create(Product product, Long categoryId) {
        if (productRepository.findBySku(product.getSku()).isPresent()) {
            throw new BusinessException("SKU already exists: " + product.getSku());
        }
        product.setId(null);
        if (categoryId != null) {
            product.setCategory(categoryService.findById(categoryId));
        }
        return productRepository.save(product);
    }

    public Product update(Long id, Product changes) {
        Product existing = findById(id);
        existing.setName(changes.getName());
        existing.setPrice(changes.getPrice());
        existing.setStockQuantity(changes.getStockQuantity());
        return productRepository.save(existing);
    }

    /** Decrease stock; used by OrderService when an order is placed. */
    public void reserveStock(Product product, int quantity) {
        if (product.getStockQuantity() < quantity) {
            throw new BusinessException("Insufficient stock for " + product.getSku()
                    + ": requested " + quantity + ", available " + product.getStockQuantity());
        }
        product.setStockQuantity(product.getStockQuantity() - quantity);
        productRepository.save(product);
    }

    /** Return stock; used by OrderService when an order is cancelled. */
    public void releaseStock(Product product, int quantity) {
        product.setStockQuantity(product.getStockQuantity() + quantity);
        productRepository.save(product);
    }

    public void delete(Long id) {
        productRepository.delete(findById(id));
    }
}
