
package com.forest.ecommerce.controller;

import com.forest.ecommerce.dto.OrderRequestDTO;
import com.forest.ecommerce.dto.OrderResponseDTO;
import com.forest.ecommerce.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@SecurityRequirement(name = "bearerAuth")
@RestController
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/api/orders")
    public String placeOrder(
            @Valid @RequestBody OrderRequestDTO dto,
            Authentication authentication) {

        return orderService.placeOrder(dto, authentication);
    }

    @GetMapping("/api/orders/{id}")
    public OrderResponseDTO getOrderById(
            @PathVariable Long id,
            Authentication authentication) {

        return orderService.getOrderById(id, authentication);
    }

    @GetMapping("/api/orders")
    public List<OrderResponseDTO> getAllOrders(
            Authentication authentication) {

        return orderService.getAllOrders(authentication);
    }
}
