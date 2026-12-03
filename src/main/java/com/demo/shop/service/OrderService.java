package com.demo.shop.service;

import com.demo.shop.dto.CreateOrderRequest;
import com.demo.shop.entity.Customer;
import com.demo.shop.entity.Order;
import com.demo.shop.entity.OrderItem;
import com.demo.shop.entity.OrderStatus;
import com.demo.shop.entity.Product;
import com.demo.shop.exception.BusinessException;
import com.demo.shop.exception.ResourceNotFoundException;
import com.demo.shop.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerService customerService;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository,
                        CustomerService customerService,
                        ProductService productService) {
        this.orderRepository = orderRepository;
        this.customerService = customerService;
        this.productService = productService;
    }

    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Order findById(Long id) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) {
            throw new ResourceNotFoundException("Order", id);
        }
        return order;
    }

    @Transactional(readOnly = true)
    public List<Order> findByCustomer(Long customerId) {
        customerService.findById(customerId);
        return orderRepository.findByCustomerId(customerId);
    }

    /** Places an order: validates the customer, reserves stock and computes the total. */
    public Order placeOrder(CreateOrderRequest request) {
        Customer customer = customerService.findById(request.getCustomerId());

        Order order = new Order();
        order.setCustomer(customer);
        order.setShippingAddress(request.getShippingAddress() != null
                ? request.getShippingAddress()
                : customer.getAddress());

        for (CreateOrderRequest.Line line : request.getItems()) {
            Product product = productService.findById(line.getProductId());
            productService.reserveStock(product, line.getQuantity());
            order.addItem(new OrderItem(product, line.getQuantity()));
        }
        order.recalculateTotal();
        return orderRepository.save(order);
    }

    public Order updateStatus(Long id, OrderStatus newStatus) {
        Order order = findById(id);
        validateTransition(order.getStatus(), newStatus);
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    public Order cancel(Long id) {
        Order order = findById(id);
        if (order.getStatus() != OrderStatus.CREATED && order.getStatus() != OrderStatus.PAID) {
            throw new BusinessException("Order " + id + " cannot be cancelled in status " + order.getStatus());
        }
        for (OrderItem item : order.getItems()) {
            productService.releaseStock(item.getProduct(), item.getQuantity());
        }
        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    private void validateTransition(OrderStatus from, OrderStatus to) {
        boolean ok;
        switch (to) {
            case PAID:      ok = from == OrderStatus.CREATED; break;
            case SHIPPED:   ok = from == OrderStatus.PAID; break;
            case DELIVERED: ok = from == OrderStatus.SHIPPED; break;
            default:        ok = false;
        }
        if (!ok) {
            throw new BusinessException("Invalid status transition " + from + " -> " + to);
        }
    }
}
