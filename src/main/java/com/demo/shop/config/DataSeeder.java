package com.demo.shop.config;

import com.demo.shop.entity.Category;
import com.demo.shop.entity.Customer;
import com.demo.shop.entity.Product;
import com.demo.shop.repository.CategoryRepository;
import com.demo.shop.repository.CustomerRepository;
import com.demo.shop.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Loads sample data on startup (disabled for the "test" profile). */
@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    public DataSeeder(CategoryRepository categoryRepository,
                      ProductRepository productRepository,
                      CustomerRepository customerRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) {
            return;
        }
        Category electronics = categoryRepository.save(new Category("Electronics", "Gadgets and devices"));
        Category books = categoryRepository.save(new Category("Books", "Printed and digital books"));
        Category home = categoryRepository.save(new Category("Home", "Home and kitchen"));

        productRepository.save(new Product("EL-1001", "Wireless Headphones", new BigDecimal("79.99"), 50, electronics));
        productRepository.save(new Product("EL-1002", "USB-C Charger", new BigDecimal("19.99"), 200, electronics));
        productRepository.save(new Product("BK-2001", "Clean Code", new BigDecimal("34.50"), 25, books));
        productRepository.save(new Product("BK-2002", "Effective Java", new BigDecimal("42.00"), 8, books));
        productRepository.save(new Product("HM-3001", "Coffee Grinder", new BigDecimal("55.00"), 15, home));

        customerRepository.save(new Customer("Asha", "Rao", "asha.rao@example.com", "555-0101", "12 Park Street"));
        customerRepository.save(new Customer("John", "Miller", "john.miller@example.com", "555-0102", "88 Lake View Road"));

        log.info("Seeded {} categories, {} products, {} customers",
                categoryRepository.count(), productRepository.count(), customerRepository.count());
    }
}
