package com.infy.project.smart_retail.entity.analytics;

import com.infy.project.smart_retail.entity.Product;
import com.infy.project.smart_retail.entity.storeentity.Store;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;

@Entity
public class Inventory {
  @Id
    private Integer id;
  @ManyToOne
  private Store store;

  @ManyToOne
  private Product product;

  private Integer quantity;

  private LocalDate expiryDate;
}
