package com.infy.project.smart_retail.controller;

import com.infy.project.smart_retail.dto.APIResponse;
import com.infy.project.smart_retail.dto.ProductDTO;
import com.infy.project.smart_retail.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/product")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/getallproducts")
    public ResponseEntity<APIResponse<List<ProductDTO>>> getAllProducts(){
        return new ResponseEntity<>(APIResponse.success("PRODUCT_LIST_RETRIEVAL_SUCCESS" ,this.productService.getAllProducts(), "Successfully retrieved all products"), HttpStatus.OK);
    }
}
