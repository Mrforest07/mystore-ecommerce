
package com.forest.ecommerce;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.forest.ecommerce.entity.Order;
import com.forest.ecommerce.entity.OrderStatus;
import com.forest.ecommerce.entity.Product;
import com.forest.ecommerce.entity.User;
import com.forest.ecommerce.repository.OrderRepository;
import com.forest.ecommerce.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.hamcrest.Matchers.hasSize;

import org.springframework.test.context.ActiveProfiles;

import com.forest.ecommerce.repository.ProductRepository;

import org.springframework.transaction.annotation.Propagation;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class EcommerceApiApplicationTests {

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private OrderRepository orderRepository;


	// Existing product tests

	@Test
	void requestingMissingProductShouldReturn404() throws Exception {
		mockMvc.perform(get("/api/products/999999"))
				.andExpect(status().isNotFound());
	}

	@Test
	void negativePriceShouldReturn400() throws Exception {
		String productJson = """
                {
                    "name": "Test Mouse",
                    "price": -100,
                    "stock": 5
                }
                """;

		mockMvc.perform(post("/api/products")
						.with(jwt().authorities(
								new SimpleGrantedAuthority("ROLE_ADMIN")
						))
						.contentType(MediaType.APPLICATION_JSON)
						.content(productJson))
				.andExpect(status().isBadRequest());
	}

	@Test
	void getAllProductsShouldReturn200() throws Exception {
		mockMvc.perform(get("/api/products"))
				.andExpect(status().isOk());
	}

	@Test

	void existingProductShouldReturn200() throws Exception {

		Product product = new Product("Test Product", 499.0, 10);
		Product savedProduct = productRepository.save(product);

		mockMvc.perform(get("/api/products/" + savedProduct.getId()))
				.andExpect(status().isOk());
	}

	@Test
	void negativePageNumberShouldReturn400() throws Exception {
		mockMvc.perform(get("/api/products/page?page=-1"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void invalidSortFieldShouldReturn400() throws Exception {
		mockMvc.perform(get("/api/products/page?sortBy=password"))
				.andExpect(status().isBadRequest());
	}


	// Order ownership tests

	@Test
	void userCanAccessTheirOwnOrder() throws Exception {

		User user = createUser("owner_" + UUID.randomUUID());
		Order order = createOrder(user);

		mockMvc.perform(get("/api/orders/" + order.getId())
						.with(jwt()
								.jwt(token -> token.subject(user.getUsername()))
								.authorities(new SimpleGrantedAuthority("ROLE_USER"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(order.getId().intValue()));
	}

	@Test
	void userCannotAccessAnotherUsersOrder() throws Exception {

		User owner = createUser("owner_" + UUID.randomUUID());
		User otherUser = createUser("other_" + UUID.randomUUID());

		Order order = createOrder(owner);

		mockMvc.perform(get("/api/orders/" + order.getId())
						.with(jwt()
								.jwt(token -> token.subject(otherUser.getUsername()))
								.authorities(new SimpleGrantedAuthority("ROLE_USER"))))
				.andExpect(status().isNotFound());
	}



	@Test
	void adminCanAccessAnotherUsersOrder() throws Exception {

		User owner = createUser("owner_" + UUID.randomUUID());
		User admin = createUser("admin_" + UUID.randomUUID());

		Order order = createOrder(owner);

		mockMvc.perform(get("/api/orders/" + order.getId())
						.with(jwt()
								.jwt(token -> token.subject(admin.getUsername()))
								.authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(order.getId().intValue()));
	}

	@Test
	void userCanOnlyListTheirOwnOrders() throws Exception {

		User user1 = createUser("user1_" + UUID.randomUUID());
		User user2 = createUser("user2_" + UUID.randomUUID());

		Order order1 = createOrder(user1);
		Order order2 = createOrder(user2);

		mockMvc.perform(get("/api/orders")
						.with(jwt()
								.jwt(token -> token.subject(user1.getUsername()))
								.authorities(new SimpleGrantedAuthority("ROLE_USER"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(order1.getId().intValue()));
	}

	@Test
	void adminCanListOrdersFromMultipleUsers() throws Exception {

		User user1 = createUser("user1_" + UUID.randomUUID());
		User user2 = createUser("user2_" + UUID.randomUUID());
		User admin = createUser("admin_" + UUID.randomUUID());

		Order order1 = createOrder(user1);
		Order order2 = createOrder(user2);

		mockMvc.perform(get("/api/orders")
						.with(jwt()
								.jwt(token -> token.subject(admin.getUsername()))
								.authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath(
						"$[?(@.id == " + order1.getId() + ")]",
						hasSize(1)
				))
				.andExpect(jsonPath(
						"$[?(@.id == " + order2.getId() + ")]",
						hasSize(1)
				));
	}
	@Test
	void duplicateProductIdsShouldReturn400() throws Exception {

		User user = createUser("buyer_" + UUID.randomUUID());

		Product product = productRepository.save(
				new Product("Duplicate Test Mouse", 500.0, 10)
		);

		String orderJson = """
            {
                "items": [
                    {
                        "productId": %d,
                        "quantity": 1
                    },
                    {
                        "productId": %d,
                        "quantity": 2
                    }
                ]
            }
            """.formatted(product.getId(), product.getId());

		mockMvc.perform(post("/api/orders")
						.with(jwt()
								.jwt(token -> token.subject(user.getUsername()))
								.authorities(new SimpleGrantedAuthority("ROLE_USER")))
						.contentType(MediaType.APPLICATION_JSON)
						.content(orderJson))
				.andExpect(status().isBadRequest());

		assertEquals(10, productRepository.findById(product.getId())
				.orElseThrow().getStock());

		assertEquals(0, orderRepository.findByUser_Username(user.getUsername()).size());
	}

	@Test
	void successfulOrderShouldReduceStockAndCalculateTotal() throws Exception {

		User user = createUser("buyer_" + UUID.randomUUID());

		Product product1 = productRepository.save(
				new Product("Test Mouse", 100.0, 10)
		);

		Product product2 = productRepository.save(
				new Product("Test Keyboard", 50.0, 5)
		);

		String orderJson = """
            {
                "items": [
                    {
                        "productId": %d,
                        "quantity": 2
                    },
                    {
                        "productId": %d,
                        "quantity": 1
                    }
                ]
            }
            """.formatted(product1.getId(), product2.getId());

		mockMvc.perform(post("/api/orders")
						.with(jwt()
								.jwt(token -> token.subject(user.getUsername()))
								.authorities(new SimpleGrantedAuthority("ROLE_USER")))
						.contentType(MediaType.APPLICATION_JSON)
						.content(orderJson))
				.andExpect(status().isOk());

		Product updatedProduct1 = productRepository.findById(product1.getId())
				.orElseThrow();

		Product updatedProduct2 = productRepository.findById(product2.getId())
				.orElseThrow();

		assertEquals(8, updatedProduct1.getStock());
		assertEquals(4, updatedProduct2.getStock());

		Order savedOrder = orderRepository.findByUser_Username(user.getUsername())
				.get(0);

		assertEquals(
				0,
				savedOrder.getTotalAmount().compareTo(new BigDecimal("250.00"))
		);
	}


	@Test
	void insufficientStockShouldReturn409AndNotReduceStock() throws Exception {

		User user = createUser("buyer_" + UUID.randomUUID());

		Product product = productRepository.save(
				new Product("Limited Stock Mouse", 500.0, 1)
		);

		String orderJson = """
            {
                "items": [
                    {
                        "productId": %d,
                        "quantity": 2
                    }
                ]
            }
            """.formatted(product.getId());

		mockMvc.perform(post("/api/orders")
						.with(jwt()
								.jwt(token -> token.subject(user.getUsername()))
								.authorities(new SimpleGrantedAuthority("ROLE_USER")))
						.contentType(MediaType.APPLICATION_JSON)
						.content(orderJson))
				.andExpect(status().isConflict());

		Product unchangedProduct = productRepository.findById(product.getId())
				.orElseThrow();

		assertEquals(1, unchangedProduct.getStock());

		assertEquals(
				0,
				orderRepository.findByUser_Username(user.getUsername()).size()
		);
	}

	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void failedMultiItemOrderShouldRollbackPreviousStockReduction() throws Exception {

		User user = createUser("buyer_" + UUID.randomUUID());

		// Product A: sufficient stock
		Product productA = productRepository.save(
				new Product("Rollback Mouse", 100.0, 10)
		);

		// Product B: insufficient stock
		Product productB = productRepository.save(
				new Product("Rollback Keyboard", 200.0, 1)
		);

		String orderJson = """
            {
                "items": [
                    {
                        "productId": %d,
                        "quantity": 2
                    },
                    {
                        "productId": %d,
                        "quantity": 5
                    }
                ]
            }
            """.formatted(productA.getId(), productB.getId());

		mockMvc.perform(post("/api/orders")
						.with(jwt()
								.jwt(token -> token.subject(user.getUsername()))
								.authorities(new SimpleGrantedAuthority("ROLE_USER")))
						.contentType(MediaType.APPLICATION_JSON)
						.content(orderJson))
				.andExpect(status().isConflict());

		// Both products must retain their original stock.
		Product updatedA = productRepository.findById(productA.getId())
				.orElseThrow();

		Product updatedB = productRepository.findById(productB.getId())
				.orElseThrow();

		assertEquals(10, updatedA.getStock());
		assertEquals(1, updatedB.getStock());

		// No partial order should be saved.
		assertEquals(
				0,
				orderRepository.findByUser_Username(user.getUsername()).size()
		);
	}

	@Test
	void zeroQuantityShouldReturn400() throws Exception {

		User user = createUser("buyer_" + UUID.randomUUID());

		Product product = productRepository.save(
				new Product("Invalid Quantity Test Mouse", 500.0, 10)
		);

		String orderJson = """
            {
                "items": [
                    {
                        "productId": %d,
                        "quantity": 0
                    }
                ]
            }
            """.formatted(product.getId());

		mockMvc.perform(post("/api/orders")
						.with(jwt()
								.jwt(token -> token.subject(user.getUsername()))
								.authorities(new SimpleGrantedAuthority("ROLE_USER")))
						.contentType(MediaType.APPLICATION_JSON)
						.content(orderJson))
				.andExpect(status().isBadRequest());

		assertEquals(10, productRepository.findById(product.getId())
				.orElseThrow().getStock());

		assertEquals(0, orderRepository.findByUser_Username(user.getUsername()).size());
	}


	// Test data helpers

	private User createUser(String username) {

		User user = new User();

		user.setUsername(username);
		user.setPassword("test-password");

		return userRepository.save(user);
	}

	private Order createOrder(User user) {

		Order order = new Order();

		order.setUser(user);
		order.setTotalAmount(BigDecimal.ZERO);
		order.setStatus(OrderStatus.PENDING);

		return orderRepository.save(order);
	}
}
