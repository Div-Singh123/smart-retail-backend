package com.infy.project.smart_retail.entity;


import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

@Entity
@Data
@ToString
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer productId;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "category_name", nullable = false)
    private String categoryName;

    @Column(name = "price", nullable = false)
    private Integer price;
}
