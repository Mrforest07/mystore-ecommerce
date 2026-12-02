
package com.forest.ecommerce.service;

import com.forest.ecommerce.dto.ProductRequestDTO;
import com.forest.ecommerce.dto.ProductResponseDTO;
import com.forest.ecommerce.entity.Product;
import com.forest.ecommerce.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // CREATE PRODUCT
    public ProductResponseDTO addProduct(ProductRequestDTO dto) {
        Product product = convertToEntity(dto);
        Product savedProduct = productRepository.save(product);
        return convertToDTO(savedProduct);
    }

    // FIND PRODUCT BY ID (internal use)
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found with id: " + id
                        )
                );
    }


    // CHECK PRODUCT STOCK BEFORE PURCHASE

    public Product checkStock(Long productId, int quantity) {

        if (quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero"
            );
        }

        Product product = getProductById(productId);

        if (product.getStock() < quantity) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Insufficient stock. Available stock: "
                            + product.getStock()
            );
        }

        return product;
    }


    @Transactional
    public Product reduceStock(Long productId, int quantity) {

        // 1. Validate quantity
        if (quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Quantity must be greater than zero"
            );
        }

        // 2. Fetch product with database write lock
        Product product = productRepository
                .findByIdForUpdate(productId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found with id: " + productId
                        )
                );

        // 3. Check available stock
        if (product.getStock() < quantity) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Insufficient stock. Available stock: "
                            + product.getStock()
            );
        }

        // 4. Reduce stock
        product.setStock(product.getStock() - quantity);

        // 5. Return updated product
        return product;
    }




    // GET PRODUCT BY ID
    public ProductResponseDTO getProductByIdDTO(Long id) {
        Product product = getProductById(id);
        return convertToDTO(product);
    }

    // GET ALL PRODUCTS
    public List<ProductResponseDTO> getAllProductsDTO() {
        return productRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // UPDATE PRODUCT
    public ProductResponseDTO updateProductDTO(
            Long id, ProductRequestDTO dto) {

        Product existingProduct = getProductById(id);

        existingProduct.setName(dto.getName());
        existingProduct.setPrice(dto.getPrice());
        existingProduct.setStock(dto.getStock());

        Product updatedProduct = productRepository.save(existingProduct);

        return convertToDTO(updatedProduct);
    }

    // DELETE PRODUCT
    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productRepository.delete(product);
    }

    // PAGINATION + DTO
    public Page<ProductResponseDTO> getAllProductsDTO(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    // CONVERT REQUEST DTO TO ENTITY
    private Product convertToEntity(ProductRequestDTO dto) {
        Product product = new Product();

        product.setName(dto.getName());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());

        return product;
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private ProductResponseDTO convertToDTO(Product product) {
        return new ProductResponseDTO(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getStock()
        );
    }
}
