package com.infy.project.smart_retail.repository;

import com.infy.project.smart_retail.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface    ProductRepository extends JpaRepository<Product,Integer> {
}
