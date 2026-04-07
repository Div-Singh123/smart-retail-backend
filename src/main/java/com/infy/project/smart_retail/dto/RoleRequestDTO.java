package com.infy.project.smart_retail.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RoleRequestDTO {
    @NotBlank(message = "Role is required")
    private String role;
}

