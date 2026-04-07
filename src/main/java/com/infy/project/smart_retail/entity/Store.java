package com.infy.project.smart_retail.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import lombok.Data;

@Entity
@Data
public class Store {
   
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;
    private String location;
    private String type;
    private Integer size;
    private Integer number_of_aisles;


// @OneToMany(mappedBy = "store")
// private List<User> users;


}

