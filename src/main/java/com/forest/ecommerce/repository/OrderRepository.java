
package com.forest.ecommerce.repository;

import com.forest.ecommerce.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByIdAndUser_Username(Long id, String username);

    List<Order> findByUser_Username(String username);
}
