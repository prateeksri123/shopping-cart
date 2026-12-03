package com.demo.shop.dto;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

public class CreateOrderRequest {

    @NotNull
    private Long customerId;

    private String shippingAddress;

    @Valid
    @NotEmpty
    private List<Line> items = new ArrayList<Line>();

    public static class Line {
        @NotNull
        private Long productId;

        @Min(1)
        private int quantity;

        public Line() { }

        public Line(Long productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
    }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
    public List<Line> getItems() { return items; }
    public void setItems(List<Line> items) { this.items = items; }
}
