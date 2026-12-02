
package com.forest.ecommerce.dto;

import com.forest.ecommerce.entity.OrderStatus;
import java.math.BigDecimal;
import java.util.List;

public class OrderResponseDTO {

    private Long id;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private List<OrderItemResponseDTO> items;

    public OrderResponseDTO(
            Long id,
            BigDecimal totalAmount,
            OrderStatus status,
            List<OrderItemResponseDTO> items) {

        this.id = id;
        this.totalAmount = totalAmount;
        this.status = status;
        this.items = items;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public List<OrderItemResponseDTO> getItems() {
        return items;
    }
}
