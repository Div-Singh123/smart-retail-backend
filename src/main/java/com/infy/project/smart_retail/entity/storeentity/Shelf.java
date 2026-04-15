package com.infy.project.smart_retail.entity.storeentity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


@Entity
@Table(name = "shelf")
@Data
@NoArgsConstructor
@ToString
public class Shelf {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "shelf_id")
    private Integer shelfId;

    @Column(name = "aisle_number", nullable = false)
    private Integer aisleNumber;

    @Column(name = "shelf_section", nullable = false)
    private String shelfSection; // e.g., Top-A, Middle-C

    // One shelf is mapped to one sensor
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "sensor_id")
    private Sensor sensor;

    //one store can have multiple shelves
    @ManyToOne
    @JoinColumn(name = "store_id")
    private Store store;
}
