package com.infy.project.smart_retail.service;

import com.infy.project.smart_retail.dto.ProductDTO;
import com.infy.project.smart_retail.entity.Product;
import com.infy.project.smart_retail.repository.ProductRepository;
import com.smartretail.dto.ProductDTO;
import com.smartretail.entity.Product;
import com.smartretail.exception.ProductException;
import com.smartretail.repository.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;

    public ProductService(ProductRepository productRepository, ModelMapper modelMapper) {
        this.productRepository = productRepository;
        this.modelMapper = modelMapper;
    }

    public List<ProductDTO> getAllProducts(){
        List<ProductDTO> dtoList = new ArrayList<>();
        this.productRepository.findAll().forEach(product -> {dtoList.add(this.modelMapper.map(product, ProductDTO.class));});
        return dtoList;
    }

    public ProductDTO getProductById(Integer id){
        Optional<Product> optional = productRepository.findById(id);
        Product product = optional.orElseThrow(() -> new ProductException("error.product.not_found", "PRODUCT_NOT_FOUND", HttpStatus.NOT_FOUND));
        return this.modelMapper.map(product, ProductDTO.class);
    }
}

