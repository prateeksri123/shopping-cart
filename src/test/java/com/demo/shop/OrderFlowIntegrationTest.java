package com.demo.shop;

import com.demo.shop.dto.CreateOrderRequest;
import com.demo.shop.dto.PaymentRequest;
import com.demo.shop.entity.Category;
import com.demo.shop.entity.Customer;
import com.demo.shop.entity.Order;
import com.demo.shop.entity.OrderStatus;
import com.demo.shop.entity.Payment;
import com.demo.shop.entity.PaymentStatus;
import com.demo.shop.entity.Product;
import com.demo.shop.exception.BusinessException;
import com.demo.shop.service.CategoryService;
import com.demo.shop.service.CustomerService;
import com.demo.shop.service.OrderService;
import com.demo.shop.service.PaymentService;
import com.demo.shop.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderFlowIntegrationTest {

    @Autowired private CategoryService categoryService;
    @Autowired private ProductService productService;
    @Autowired private CustomerService customerService;
    @Autowired private OrderService orderService;
    @Autowired private PaymentService paymentService;

    @Test
    void placeOrderPayAndRefund() {
        Category cat = categoryService.create(new Category("Toys", "Kids toys"));
        Product car = productService.create(
                new Product("TY-1", "Toy Car", new BigDecimal("10.00"), 5, null), cat.getId());
        Product ball = productService.create(
                new Product("TY-2", "Ball", new BigDecimal("2.50"), 10, null), cat.getId());
        Customer cust = customerService.register(
                new Customer("Test", "User", "test.user@example.com", null, "1 Test Lane"));

        CreateOrderRequest req = new CreateOrderRequest();
        req.setCustomerId(cust.getId());
        req.setItems(Arrays.asList(
                new CreateOrderRequest.Line(car.getId(), 2),
                new CreateOrderRequest.Line(ball.getId(), 4)));

        Order order = orderService.placeOrder(req);
        assertEquals(0, new BigDecimal("30.00").compareTo(order.getTotalAmount()));
        assertEquals(OrderStatus.CREATED, order.getStatus());
        assertEquals("1 Test Lane", order.getShippingAddress());
        assertEquals(3, productService.findById(car.getId()).getStockQuantity());

        Payment payment = paymentService.pay(new PaymentRequest(order.getId(), "card"));
        assertEquals(PaymentStatus.COMPLETED, payment.getStatus());
        assertEquals("CARD", payment.getMethod());
        assertEquals(OrderStatus.PAID, orderService.findById(order.getId()).getStatus());

        Payment refunded = paymentService.refund(payment.getId());
        assertEquals(PaymentStatus.REFUNDED, refunded.getStatus());
        assertEquals(OrderStatus.CANCELLED, orderService.findById(order.getId()).getStatus());
        assertEquals(5, productService.findById(car.getId()).getStockQuantity());
    }

    @Test
    void rejectsOrderWhenStockIsInsufficient() {
        Product p = productService.create(
                new Product("LIM-1", "Limited Item", new BigDecimal("99.00"), 1, null), null);
        Customer c = customerService.register(
                new Customer("Low", "Stock", "low.stock@example.com", null, null));

        CreateOrderRequest req = new CreateOrderRequest();
        req.setCustomerId(c.getId());
        req.setItems(Arrays.asList(new CreateOrderRequest.Line(p.getId(), 2)));

        assertThrows(BusinessException.class, () -> orderService.placeOrder(req));
    }

    @Test
    void rejectsDuplicateCustomerEmail() {
        customerService.register(new Customer("A", "B", "dup@example.com", null, null));
        assertThrows(BusinessException.class,
                () -> customerService.register(new Customer("C", "D", "DUP@example.com", null, null)));
    }
}
