package com.infy.project.smart_retail.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UserDTO {

    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    private String email;

    @Size(min = 4, message = "Password must be at least 4 characters")
    private String password;

    @NotBlank(message = "Phone is required")
    private String phone;

    // @NotBlank(message = "Role is required")
    // private String role;

        
    // private Integer storeId;
}
