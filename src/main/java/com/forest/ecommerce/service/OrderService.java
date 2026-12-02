
package com.forest.ecommerce.service;

import com.forest.ecommerce.dto.OrderRequestDTO;
import com.forest.ecommerce.dto.OrderItemRequestDTO;
import com.forest.ecommerce.dto.OrderResponseDTO;
import com.forest.ecommerce.dto.OrderItemResponseDTO;

import com.forest.ecommerce.entity.Order;
import com.forest.ecommerce.entity.OrderItem;
import com.forest.ecommerce.entity.OrderStatus;
import com.forest.ecommerce.entity.Product;
import com.forest.ecommerce.entity.User;

import com.forest.ecommerce.repository.OrderRepository;
import com.forest.ecommerce.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final ProductService productService;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public OrderService(
            ProductService productService,
            OrderRepository orderRepository,
            UserRepository userRepository) {

        this.productService = productService;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    // Place an order containing multiple products
    @Transactional
    public String placeOrder(
            OrderRequestDTO dto,
            Authentication authentication) {

        // 1. Find the authenticated database user
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Authenticated user not found"
                ));

        // 2. Reject duplicate product IDs
        Set<Long> productIds = new HashSet<>();

        for (OrderItemRequestDTO itemDTO : dto.getItems()) {

            if (!productIds.add(itemDTO.getProductId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate product ID: " + itemDTO.getProductId()
                );
            }
        }

        // 3. Create the order
        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;

        // 4. Process each product in the request
        for (OrderItemRequestDTO itemDTO : dto.getItems()) {

            // Reduce product stock
            Product product = productService.reduceStock(
                    itemDTO.getProductId(),
                    itemDTO.getQuantity()
            );

            // Calculate unit price and item total
            BigDecimal unitPrice = BigDecimal.valueOf(product.getPrice());

            BigDecimal itemTotal = unitPrice.multiply(
                    BigDecimal.valueOf(itemDTO.getQuantity())
            );

            totalAmount = totalAmount.add(itemTotal);

            // Create order item
            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(itemDTO.getQuantity());
            item.setPrice(unitPrice);
            item.setOrder(order);

            order.getItems().add(item);
        }

        // 5. Set combined order total
        order.setTotalAmount(totalAmount);

        // 6. Save order and associated items
        Order savedOrder = orderRepository.save(order);

        return "Order placed successfully! Order ID: "
                + savedOrder.getId();
    }

    // Get one order
    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(
            Long id,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );

        Order order;

        if (isAdmin) {

            // Admin can view any order
            order = orderRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Order not found"
                    ));

        } else {

            // User can view only their own orders
            order = orderRepository.findByIdAndUser_Username(
                            id,
                            authentication.getName()
                    )
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Order not found"
                    ));
        }

        return convertToDTO(order);
    }

    // Get all orders
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getAllOrders(
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );

        List<Order> orders;

        if (isAdmin) {

            // Admin sees all orders
            orders = orderRepository.findAll();

        } else {

            // User sees only their own orders
            orders = orderRepository.findByUser_Username(
                    authentication.getName()
            );
        }

        return orders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Convert Order entity into response DTO
    private OrderResponseDTO convertToDTO(Order order) {

        List<OrderItemResponseDTO> itemDTOs =
                order.getItems()
                        .stream()
                        .map(item -> new OrderItemResponseDTO(
                                item.getProduct().getId(),
                                item.getProduct().getName(),
                                item.getQuantity(),
                                item.getPrice()
                        ))
                        .collect(Collectors.toList());

        return new OrderResponseDTO(
                order.getId(),
                order.getTotalAmount(),
                order.getStatus(),
                itemDTOs
        );
    }
}
