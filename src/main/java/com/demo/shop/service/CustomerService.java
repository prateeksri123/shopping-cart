package com.demo.shop.service;

import com.demo.shop.entity.Customer;
import com.demo.shop.exception.BusinessException;
import com.demo.shop.exception.ResourceNotFoundException;
import com.demo.shop.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Customer findById(Long id) {
        Customer customer = customerRepository.findById(id).orElse(null);
        if (customer == null) {
            throw new ResourceNotFoundException("Customer", id);
        }
        return customer;
    }

    @Transactional(readOnly = true)
    public Customer findByEmail(String email) {
        Customer customer = customerRepository.findByEmailIgnoreCase(email).orElse(null);
        if (customer == null) {
            throw new ResourceNotFoundException("Customer", email);
        }
        return customer;
    }

    public Customer register(Customer customer) {
        if (customerRepository.existsByEmailIgnoreCase(customer.getEmail())) {
            throw new BusinessException("Email already registered: " + customer.getEmail());
        }
        customer.setId(null);
        return customerRepository.save(customer);
    }

    public Customer update(Long id, Customer changes) {
        Customer existing = findById(id);
        existing.setFirstName(changes.getFirstName());
        existing.setLastName(changes.getLastName());
        existing.setPhone(changes.getPhone());
        existing.setAddress(changes.getAddress());
        return customerRepository.save(existing);
    }

    public void delete(Long id) {
        customerRepository.delete(findById(id));
    }
}
