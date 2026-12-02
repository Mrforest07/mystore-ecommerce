package com.forest.ecommerce.dto;

public class ProductResponseDTO {

    private Long id;
    private String name;
    private double price;
    private int stock;

    public ProductResponseDTO() {
    }

    public ProductResponseDTO(Long id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }
}