package com.forest.ecommerce.dto;

import java.math.BigDecimal;

public class OrderItemResponseDTO {
    private Long productId;
    private String productName;
    private int quantity;
    private BigDecimal price;


    public OrderItemResponseDTO(Long productId, String productName, int quantity, BigDecimal price) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }
}