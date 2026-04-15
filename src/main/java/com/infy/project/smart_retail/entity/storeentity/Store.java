package com.infy.project.smart_retail.entity.storeentity;


import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "store")
@Data
@NoArgsConstructor
@ToString
public class Store {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "store_id")
    private Integer storeId;

    @Column(name = "store_name", nullable = false)
    private String storeName;

    @Column(name = "location", nullable = false)
    private String location;

    @Column(name = "type", nullable = false)
    private String type;

    @Column(name = "size", nullable = false)
    private Integer size;

    @Column(name = "number_of_aisles", nullable = false)
    private Integer numberOfAisles;

    @Column(name = "operating_hours", nullable = false)
    private String operatingHours;

    @Column(name = "user_id",  nullable = false)
    private Integer userId;
}
